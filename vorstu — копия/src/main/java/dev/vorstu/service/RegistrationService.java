package dev.vorstu.service;

import dev.vorstu.dto.RegistrationCsvRow;
import dev.vorstu.dto.RegistrationResponse;
import dev.vorstu.entities.*;
import dev.vorstu.exceptions.BadRequestException;
import dev.vorstu.exceptions.ConflictException;
import dev.vorstu.exceptions.ResourceNotFoundException;
import dev.vorstu.repository.*;
import dev.vorstu.utils.EmailUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Random;

@Service
public class RegistrationService {

    private final RegistrationRequestRepository requestRepository;
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final EmailUtil emailUtil;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(RegistrationRequestRepository requestRepository,
                               GroupRepository groupRepository,
                               StudentRepository studentRepository,
                               TeacherRepository teacherRepository,
                               UserRepository userRepository,
                               EmailUtil emailUtil,
                               PasswordEncoder passwordEncoder) {
        this.requestRepository = requestRepository;
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.emailUtil = emailUtil;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public RegistrationResponse processCsvRows(List<RegistrationCsvRow> rows) {
        RegistrationResponse response = new RegistrationResponse();
        response.setTotalRows(rows.size());

        for (int i = 0; i < rows.size(); i++) {
            RegistrationCsvRow row = rows.get(i);
            try {
                validateRow(row, i);
                createRegistrationRequest(row);
                response.incrementSuccess();
            } catch (Exception e) {
                response.addError("Row " + (i + 1) + ": " + e.getMessage());
            }
        }

        return response;
    }

    private void validateRow(RegistrationCsvRow row, int rowIndex) {
        // 1. Проверка ФИО
        if (row.getFio() == null || row.getFio().isBlank()) {
            throw new BadRequestException("FIO is required");
        }

        // 2. Проверка email
        if (row.getEmail() == null || row.getEmail().isBlank()) {
            throw new BadRequestException("Email is required");
        }
        if (!isValidEmail(row.getEmail())) {
            throw new BadRequestException("Invalid email format: " + row.getEmail());
        }

        // 3. Проверка роли
        if (row.getRole() == null || row.getRole().isBlank()) {
            throw new BadRequestException("Role is required");
        }
        Role role;
        try {
            role = Role.valueOf(row.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + row.getRole() +
                    ". Allowed: STUDENT, TEACHER");
        }

        // 4. Проверка, что email уже не зарегистрирован
        if (userRepository.existsByEmail(row.getEmail())) {
            throw new ConflictException("Email already registered: " + row.getEmail());
        }

        // 5. Проверка, что email уже не в PENDING заявке
        if (requestRepository.existsByEmailAndStatus(row.getEmail(), RegistrationStatus.PENDING)) {
            throw new ConflictException("Email already has a pending registration: " + row.getEmail());
        }

        // 6. Для STUDENT проверяем группу
        if (role == Role.STUDENT) {
            if (row.getGroupName() == null || row.getGroupName().isBlank()) {
                throw new BadRequestException("Group name is required for STUDENT");
            }
            if (!groupRepository.existsByName(row.getGroupName())) {
                throw new ResourceNotFoundException("Group not found: " + row.getGroupName());
            }
        }
    }

    private void createRegistrationRequest(RegistrationCsvRow row) {
        Role role = Role.valueOf(row.getRole().toUpperCase());

        String token = UUID.randomUUID().toString();
        String temporaryPassword = generateTemporaryPassword();
        LocalDateTime now = LocalDateTime.now();

        RegistrationRequestEntity request = new RegistrationRequestEntity();
        request.setFio(row.getFio());
        request.setRole(role);
        request.setEmail(row.getEmail());
        request.setGroupName(row.getGroupName());
        request.setPhoneNumber(row.getPhoneNumber());
        request.setConfirmationToken(token);
        request.setCreatedAt(now);
        request.setExpiryDate(now.plusHours(24));
        request.setStatus(RegistrationStatus.PENDING);
        request.setTemporaryPassword(passwordEncoder.encode(temporaryPassword)); // ← СОХРАНЯЕМ ХЕШ
        requestRepository.save(request);

        String confirmationLink = "http://localhost:8080/api/registration/confirm?token=" + token;
        System.out.println("========================================");
        System.out.println("Confirmation link for " + row.getEmail() + ":");
        System.out.println(confirmationLink);
        System.out.println("Temporary password: " + temporaryPassword);
        System.out.println("========================================");

        emailUtil.sendConfirmationEmailWithPassword(
                row.getEmail(),
                row.getFio(),
                confirmationLink,
                temporaryPassword
        );
    }

    private String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    @Transactional
    public String confirmRegistration(String token) {
        RegistrationRequestEntity request = requestRepository.findByConfirmationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Registration request with token: " + token));

        if (request.getStatus() == RegistrationStatus.CONFIRMED) {
            throw new ConflictException("Registration already confirmed");
        }

        if (request.getStatus() == RegistrationStatus.EXPIRED) {
            throw new BadRequestException("Registration request has expired");
        }

        if (request.getExpiryDate().isBefore(LocalDateTime.now())) {
            request.setStatus(RegistrationStatus.EXPIRED);
            requestRepository.save(request);
            throw new BadRequestException("Confirmation link has expired");
        }

        createUserFromRequest(request);

        request.setStatus(RegistrationStatus.CONFIRMED);
        requestRepository.save(request);

        return "Registration confirmed successfully! You can now login with your temporary password.";
    }

    @Transactional
    public void createUserFromRequest(RegistrationRequestEntity request) {
        Long entityId;

        if (request.getRole() == Role.STUDENT) {
            GroupEntity group = groupRepository.findByName(request.getGroupName())
                    .orElseThrow(() -> new ResourceNotFoundException("Group" + request.getGroupName()));

            StudentEntity student = new StudentEntity();
            student.setFio(request.getFio());
            student.setGroup(group);
            student.setEmail(request.getEmail());
            student.setPhoneNumber(request.getPhoneNumber());
            entityId = studentRepository.save(student).getId();

        } else { // TEACHER
            TeacherEntity teacher = new TeacherEntity();
            teacher.setFio(request.getFio());
            teacher.setEmail(request.getEmail());
            teacher.setPhoneNumber(request.getPhoneNumber());
            entityId = teacherRepository.save(teacher).getId();
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getEmail());
        user.setPassword(request.getTemporaryPassword());
        user.setRole(request.getRole());
        user.setEntityId(entityId);

        userRepository.save(user);
    }
}