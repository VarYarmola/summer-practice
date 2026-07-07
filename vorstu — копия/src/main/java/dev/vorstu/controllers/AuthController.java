package dev.vorstu.controllers;

import dev.vorstu.dto.*;
import dev.vorstu.entities.*;
import dev.vorstu.repository.*;
import dev.vorstu.utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService,
                          JwtUtil jwtUtil,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          StudentRepository studentRepository,
                          GroupRepository groupRepository,
                          TeacherRepository teacherRepository,
                          AdminRepository adminRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentRepository = studentRepository;
        this.groupRepository = groupRepository;
        this.teacherRepository = teacherRepository;
        this.adminRepository = adminRepository;
    }

    // ------------------- LOGIN -------------------
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Генерируем токены
        String accessToken = jwtUtil.generateAccessToken(userDetails, user.getEntityId());
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        // Сохраняем Refresh Token в БД
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(LocalDateTime.now().plusDays(7)); // 7 дней
        userRepository.save(user);

        return ResponseEntity.ok(new AuthResponse(
                accessToken,
                refreshToken,
                user.getUsername(),
                user.getRole().name()
        ));
    }

    // ------------------- REGISTER -------------------
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("User with this email already exists");
        }

        Long entityId = createEntityByRole(request);
        if (entityId == null) {
            return ResponseEntity.badRequest().body("Invalid role or missing required fields");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEntityId(entityId);

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully as " + request.getRole());
    }

    // ------------------- REFRESH TOKEN -------------------
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        // Проверяем, существует ли токен в БД
        UserEntity user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        // Проверяем, не истёк ли Refresh Token
        if (user.getRefreshTokenExpiry() == null || user.getRefreshTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token has expired");
        }

        // Валидируем Refresh Token
        if (!jwtUtil.validateRefreshToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        // Генерируем новый Access Token
        String newAccessToken = jwtUtil.generateAccessToken(user, user.getEntityId());

        // Опционально: обновляем Refresh Token (если хочешь)
        // String newRefreshToken = jwtUtil.generateRefreshToken(user);
        // user.setRefreshToken(newRefreshToken);
        // user.setRefreshTokenExpiry(LocalDateTime.now().plusDays(7));
        // userRepository.save(user);

        return ResponseEntity.ok(new AuthResponse(
                newAccessToken,
                refreshToken, // Если не обновляем Refresh Token, возвращаем старый
                user.getUsername(),
                user.getRole().name()
        ));
    }

    // ------------------- LOGOUT -------------------
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestBody RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        UserEntity user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        // Удаляем Refresh Token из БД
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        userRepository.save(user);

        return ResponseEntity.ok("Logged out successfully");
    }

    // ------------------- CREATE ENTITY BY ROLE -------------------
    private Long createEntityByRole(RegisterRequest request) {
        switch (request.getRole()) {
            case STUDENT:
                GroupEntity group = groupRepository.findById(request.getGroupId())
                        .orElseThrow(() -> new RuntimeException("Group not found"));
                StudentEntity student = new StudentEntity();
                student.setFio(request.getFio());
                student.setGroup(group);
                student.setPhoneNumber(request.getPhoneNumber());
                student.setEmail(request.getEmail());
                return studentRepository.save(student).getId();

            case TEACHER:
                TeacherEntity teacher = new TeacherEntity();
                teacher.setFio(request.getFio());
                teacher.setPhoneNumber(request.getPhoneNumber());
                teacher.setEmail(request.getEmail());
                return teacherRepository.save(teacher).getId();

            case ADMIN:
                AdminEntity admin = new AdminEntity();
                admin.setFio(request.getFio());
                admin.setPhoneNumber(request.getPhoneNumber());
                admin.setEmail(request.getEmail());
                return adminRepository.save(admin).getId();

            default:
                return null;
        }
    }
}