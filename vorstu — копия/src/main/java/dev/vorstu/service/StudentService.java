package dev.vorstu.service;

import dev.vorstu.dto.Student;
import dev.vorstu.entities.GroupEntity;
import dev.vorstu.entities.Role;
import dev.vorstu.entities.StudentEntity;
import dev.vorstu.entities.UserEntity;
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
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            return studentRepository.findByGroupId(student.getGroup().getId())
                    .stream()
                    .map(studentMapper::toDto)
                    .collect(Collectors.toList());
        }
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .map(studentMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Student with ID " + id + " was not found"));
    }

    public List<Student> getStudentsByGroupId(Long groupId) {
        List<StudentEntity> entities = studentRepository.findByGroupId(groupId);
        if (entities.isEmpty()) {
            throw new RuntimeException("No students were found in group with id: " + groupId);
        }
        return entities.stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsByGroupName(String groupName) {
        GroupEntity group = groupRepository.findByName(groupName)
                .orElseThrow(() -> new RuntimeException("Group not found with name: " + groupName));

        List<StudentEntity> entities = studentRepository.findByGroupId(group.getId());
        if (entities.isEmpty()) {
            throw new RuntimeException("No students were found in group: " + groupName);
        }
        return entities.stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
    }

    public Student createStudent(Student dto) {
        GroupEntity group = groupRepository.findById(dto.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: "
                        + dto.getGroupId()));

        StudentEntity entity = studentMapper.toEntity(dto);
        entity.setGroup(group);

        StudentEntity saved = studentRepository.save(entity);
        return studentMapper.toDto(saved);
    }

    public Student updateStudent(Student id) {
        UserEntity currentUser = securityUtil.getCurrentUser();
        if (id.equals(currentUser.getEntityId())) {
            throw new RuntimeException("You can only edit your own profile");
        } else {
            return updateStudentInternal(id);
        }
    }

    private Student updateStudentInternal(Student dto) {
        if (dto.getId() == null) {
            throw new RuntimeException("ID of changing student cannot be null");
        }

        StudentEntity existing = studentRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Student with ID " + dto.getId() + " was not found"));

        existing.setFio(dto.getFio());
        existing.setPhoneNumber(dto.getPhoneNumber());

        if (dto.getGroupId() != null) {
            GroupEntity group = groupRepository.findById(dto.getGroupId())
                    .orElseThrow(() -> new RuntimeException("Group not found with id: " +
                            dto.getGroupId()));
            existing.setGroup(group);
        }

        StudentEntity updated = studentRepository.save(existing);
        return studentMapper.toDto(updated);
    }

    @Transactional
    public void deleteStudent(Long id) {
        UserEntity currentUser = securityUtil.getCurrentUser();

        if (currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admin can delete students");
        }

        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student with ID: " + id + " was not found"));

        UserEntity user = userRepository.findByEntityIdAndRole(id, Role.STUDENT)
                .orElse(null);
        if (user != null) {
            userRepository.delete(user);
        }
        userRepository.deleteByEntityId(id);
        studentRepository.delete(student);
    }
}