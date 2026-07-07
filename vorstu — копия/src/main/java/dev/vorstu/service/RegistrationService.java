package dev.vorstu.service;

import dev.vorstu.dto.RegistrationCsvRow;
import dev.vorstu.dto.RegistrationResponse;
import dev.vorstu.entities.*;
import dev.vorstu.repository.*;
import dev.vorstu.utils.EmailUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RegistrationService {

    private final RegistrationRequestRepository requestRepository;
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final EmailUtil emailUtil;

    public RegistrationService(RegistrationRequestRepository requestRepository,
                               GroupRepository groupRepository,
                               StudentRepository studentRepository,
                               TeacherRepository teacherRepository,
                               UserRepository userRepository,
                               EmailUtil emailUtil) {
        this.requestRepository = requestRepository;
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.emailUtil = emailUtil;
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
            throw new IllegalArgumentException("FIO is required");
        }

        // 2. Проверка email
        if (row.getEmail() == null || row.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!isValidEmail(row.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // 3. Проверка роли
        if (row.getRole() == null || row.getRole().isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        Role role;
        try {
            role = Role.valueOf(row.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + row.getRole() +
                    ". Allowed: STUDENT, TEACHER");
        }

        // 4. Проверка, что email уже не зарегистрирован
        if (userRepository.existsByEmail(row.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + row.getEmail());
        }

        // 5. Проверка, что email уже не в PENDING заявке
        if (requestRepository.existsByEmailAndStatus(row.getEmail(), RegistrationStatus.PENDING)) {
            throw new IllegalArgumentException("Email already has a pending registration: " + row.getEmail());
        }

        // 6. Для STUDENT проверяем группу
        if (role == Role.STUDENT) {
            if (row.getGroupName() == null || row.getGroupName().isBlank()) {
                throw new IllegalArgumentException("Group name is required for STUDENT");
            }
            if (!groupRepository.existsByName(row.getGroupName())) {
                throw new IllegalArgumentException("Group not found: " + row.getGroupName());
            }
        }

        // 7. Для TEACHER — проверяем, что email не пустой
        if (role == Role.TEACHER) {
            // группа не обязательна
        }
    }

    private void createRegistrationRequest(RegistrationCsvRow row) {
        Role role = Role.valueOf(row.getRole().toUpperCase());

        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        RegistrationRequestEntity request = new RegistrationRequestEntity();
        request.setFio(row.getFio());
        request.setRole(role);
        request.setEmail(row.getEmail());
        request.setGroupName(row.getGroupName());
        request.setPhoneNumber(row.getPhoneNumber());  // ← НОВОЕ ПОЛЕ
        request.setConfirmationToken(token);
        request.setCreatedAt(now);
        request.setExpiryDate(now.plusHours(24));
        request.setStatus(RegistrationStatus.PENDING);

        requestRepository.save(request);

        // Отправляем письмо
        String confirmationLink = "http://localhost:8080/api/registration/confirm?token=" + token;
        System.out.println("========================================");
        System.out.println("Confirmation link for " + row.getEmail() + ":");
        System.out.println(confirmationLink);
        System.out.println("========================================");

        emailUtil.sendConfirmationEmail(row.getEmail(), row.getFio(), confirmationLink);
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    @Transactional
    public String confirmRegistration(String token) {
        RegistrationRequestEntity request = requestRepository.findByConfirmationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid confirmation token"));

        if (request.getStatus() == RegistrationStatus.CONFIRMED) {
            throw new RuntimeException("Registration already confirmed");
        }

        if (request.getStatus() == RegistrationStatus.EXPIRED) {
            throw new RuntimeException("Registration request has expired");
        }

        if (request.getExpiryDate().isBefore(LocalDateTime.now())) {
            request.setStatus(RegistrationStatus.EXPIRED);
            requestRepository.save(request);
            throw new RuntimeException("Confirmation link has expired");
        }

        // Создаём пользователя и сущность
        createUserFromRequest(request);

        request.setStatus(RegistrationStatus.CONFIRMED);
        requestRepository.save(request);

        return "Registration confirmed successfully! You can now login.";
    }

    @Transactional
    public void createUserFromRequest(RegistrationRequestEntity request) {
        Long entityId;

        if (request.getRole() == Role.STUDENT) {
            GroupEntity group = groupRepository.findByName(request.getGroupName())
                    .orElseThrow(() -> new RuntimeException("Group not found: " + request.getGroupName()));

            StudentEntity student = new StudentEntity();
            student.setFio(request.getFio());
            student.setGroup(group);
            student.setEmail(request.getEmail());
            student.setPhoneNumber(request.getPhoneNumber());  // ← теперь передаём из заявки
            entityId = studentRepository.save(student).getId();

        } else { // TEACHER
            TeacherEntity teacher = new TeacherEntity();
            teacher.setFio(request.getFio());
            teacher.setEmail(request.getEmail());
            teacher.setPhoneNumber(request.getPhoneNumber());  // ← теперь передаём из заявки
            entityId = teacherRepository.save(teacher).getId();
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getEmail());
        user.setPassword(""); // Пароль будет установлен позже при первом входе
        user.setRole(request.getRole());
        user.setEntityId(entityId);

        userRepository.save(user);
    }
}