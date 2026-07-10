package dev.vorstu.service;

import dev.vorstu.dto.Student;
import dev.vorstu.entities.GroupEntity;
import dev.vorstu.entities.Role;
import dev.vorstu.entities.StudentEntity;
import dev.vorstu.entities.UserEntity;
import dev.vorstu.exceptions.AccessDeniedException;
import dev.vorstu.exceptions.ConflictException;
import dev.vorstu.exceptions.ResourceNotFoundException;
import dev.vorstu.mapping.StudentMapper;
import dev.vorstu.repository.StudentRepository;
import dev.vorstu.repository.GroupRepository;
import dev.vorstu.repository.UserRepository;
import dev.vorstu.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final StudentMapper studentMapper;
    private final SecurityUtil securityUtil;

    public StudentService(StudentRepository studentRepository,
                          StudentMapper studentMapper,
                          SecurityUtil securityUtil,
                          GroupRepository groupRepository,
                          UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
        this.securityUtil = securityUtil;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    // ---------- ПОЛУЧЕНИЕ ВСЕХ СТУДЕНТОВ ----------
    public List<Student> getAllStudents() {
        UserEntity currentUser = securityUtil.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return studentRepository.findAll()
                    .stream()
                    .map(studentMapper::toDto)
                    .collect(Collectors.toList());
        } else if (currentUser.getRole() == Role.TEACHER) {
            Long teacherId = currentUser.getEntityId();
            return studentRepository.findByTeacherId(teacherId)
                    .stream()
                    .map(studentMapper::toDto)
                    .collect(Collectors.toList());
        } else { // STUDENT
            Long studentId = currentUser.getEntityId();
            StudentEntity student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
            return studentRepository.findByGroupId(student.getGroup().getId())
                    .stream()
                    .map(studentMapper::toDto)
                    .collect(Collectors.toList());
        }
    }

    // ---------- ПОЛУЧЕНИЕ СТУДЕНТА ПО ID ----------
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .map(studentMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    // ---------- ПОЛУЧЕНИЕ СТУДЕНТОВ ПО ID ГРУППЫ ----------
    public List<Student> getStudentsByGroupId(Long groupId) {
        // Проверяем, существует ли группа
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group", groupId);
        }

        List<StudentEntity> entities = studentRepository.findByGroupId(groupId);
        if (entities.isEmpty()) {
            throw new ResourceNotFoundException("No students found in group with id: " + groupId);
        }
        return entities.stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- ПОЛУЧЕНИЕ СТУДЕНТОВ ПО НАЗВАНИЮ ГРУППЫ ----------
    public List<Student> getStudentsByGroupName(String groupName) {
        GroupEntity group = groupRepository.findByName(groupName)
                .orElseThrow(() -> new ResourceNotFoundException("Group" + groupName));

        List<StudentEntity> entities = studentRepository.findByGroupId(group.getId());
        if (entities.isEmpty()) {
            throw new ResourceNotFoundException("No students found in group: " + groupName);
        }
        return entities.stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- СОЗДАНИЕ СТУДЕНТА ----------
    @Transactional
    public Student createStudent(Student dto) {
        // Проверяем, что email не занят
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        GroupEntity group = groupRepository.findById(dto.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group", dto.getGroupId()));

        StudentEntity entity = studentMapper.toEntity(dto);
        entity.setGroup(group);

        StudentEntity saved = studentRepository.save(entity);
        return studentMapper.toDto(saved);
    }

    // ---------- ОБНОВЛЕНИЕ СТУДЕНТА ----------
    public Student updateStudent(Student dto) {
        UserEntity currentUser = securityUtil.getCurrentUser();

        // Проверяем, что студент с таким ID существует
        if (!studentRepository.existsById(dto.getId())) {
            throw new ResourceNotFoundException("Student", dto.getId());
        }

        // Проверка прав
        if (currentUser.getRole() == Role.ADMIN) {
            // ADMIN может редактировать любого
            return updateStudentInternal(dto);
        } else if (currentUser.getRole() == Role.TEACHER) {
            Long teacherId = currentUser.getEntityId();
            if (!studentRepository.isStudentInTeacherGroups(dto.getId(), teacherId)) {
                throw new AccessDeniedException("You don't have permission to edit this student");
            }
            return updateStudentInternal(dto);
        } else { // STUDENT
            Long studentId = currentUser.getEntityId();
            if (!dto.getId().equals(studentId)) {
                throw new AccessDeniedException("You can only edit your own profile");
            }
            return updateStudentInternal(dto);
        }
    }

    private Student updateStudentInternal(Student dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Student ID cannot be null");
        }

        StudentEntity existing = studentRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", dto.getId()));

        // Проверяем, что email не занят другим пользователем
        if (!existing.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        existing.setFio(dto.getFio());
        existing.setPhoneNumber(dto.getPhoneNumber());

        if (dto.getGroupId() != null) {
            GroupEntity group = groupRepository.findById(dto.getGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Group", dto.getGroupId()));
            existing.setGroup(group);
        }

        StudentEntity updated = studentRepository.save(existing);
        return studentMapper.toDto(updated);
    }

    // ---------- УДАЛЕНИЕ СТУДЕНТА ----------
    @Transactional
    public void deleteStudent(Long id) {
        UserEntity currentUser = securityUtil.getCurrentUser();

        // Только ADMIN может удалять студентов
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only admin can delete students");
        }

        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));

        // Удаляем связанного пользователя
        userRepository.findByEntityIdAndRole(id, Role.STUDENT)
                .ifPresent(userRepository::delete);

        // ❌ Убираем дублирующую строку
        // userRepository.deleteByEntityId(id);

        studentRepository.delete(student);
    }
}