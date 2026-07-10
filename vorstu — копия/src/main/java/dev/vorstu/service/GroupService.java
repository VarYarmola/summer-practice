package dev.vorstu.service;

import dev.vorstu.dto.Group;
import dev.vorstu.dto.Student;
import dev.vorstu.entities.*;
import dev.vorstu.exceptions.AccessDeniedException;
import dev.vorstu.exceptions.ConflictException;
import dev.vorstu.exceptions.ResourceNotFoundException;
import dev.vorstu.mapping.GroupMapper;
import dev.vorstu.mapping.StudentMapper;
import dev.vorstu.repository.AssignationRepository;
import dev.vorstu.repository.GroupRepository;
import dev.vorstu.repository.StudentRepository;
import dev.vorstu.repository.TeacherRepository;
import dev.vorstu.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final AssignationRepository assignationRepository;
    private final GroupMapper groupMapper;
    private final StudentMapper studentMapper;
    private final SecurityUtil securityUtil;

    public GroupService(GroupRepository groupRepository,
                        TeacherRepository teacherRepository,
                        StudentRepository studentRepository,
                        GroupMapper groupMapper,
                        StudentMapper studentMapper,
                        SecurityUtil securityUtil,
                        AssignationRepository assignationRepository) {
        this.groupRepository = groupRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.groupMapper = groupMapper;
        this.studentMapper = studentMapper;
        this.securityUtil = securityUtil;
        this.assignationRepository = assignationRepository;
    }

    // ---------- ПОЛУЧЕНИЕ ВСЕХ ГРУПП ----------
    public List<Group> getAllGroups() {
        return groupRepository.findAll()
                .stream()
                .map(groupMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- ПОЛУЧЕНИЕ ГРУППЫ ПО ID ----------
    public Group getGroupById(Long id) {
        return groupRepository.findById(id)
                .map(groupMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Group", id));
    }

    // ---------- ПОЛУЧЕНИЕ СТУДЕНТОВ ГРУППЫ ----------
    public List<Student> getStudentsByGroupId(Long groupId) {
        UserEntity currentUser = securityUtil.getCurrentUser();

        // Проверяем, существует ли группа
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group", groupId);
        }

        // TEACHER может видеть только свои группы
        if (currentUser.getRole() == Role.TEACHER) {
            Long teacherId = currentUser.getEntityId();
            boolean isTeacherOfGroup = groupRepository.findById(groupId)
                    .map(group -> group.getTeacher() != null && group.getTeacher().getId().equals(teacherId))
                    .orElse(false);
            if (!isTeacherOfGroup) {
                throw new AccessDeniedException("You don't have permission to view students of this group");
            }
        }

        // STUDENT может видеть только свою группу
        if (currentUser.getRole() == Role.STUDENT) {
            Long studentId = currentUser.getEntityId();
            StudentEntity student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
            if (!student.getGroup().getId().equals(groupId)) {
                throw new AccessDeniedException("You can only view your own group");
            }
        }

        return studentRepository.findByGroupId(groupId)
                .stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- СОЗДАНИЕ ГРУППЫ ----------
    @Transactional
    public Group createGroup(Group dto) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can create groups");
        }

        if (groupRepository.existsByName(dto.getName())) {
            throw new ConflictException("Group with name '" + dto.getName() + "' already exists");
        }

        GroupEntity entity = groupMapper.toEntity(dto);

        // Устанавливаем преподавателя, если указан
        if (dto.getTeacherId() != null) {
            TeacherEntity teacher = teacherRepository.findById(dto.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher", dto.getTeacherId()));
            entity.setTeacher(teacher);
        }

        GroupEntity saved = groupRepository.save(entity);
        return groupMapper.toDto(saved);
    }

    // ---------- ОБНОВЛЕНИЕ ГРУППЫ ----------
    @Transactional
    public Group updateGroup(Group dto) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can update groups");
        }

        if (dto.getId() == null) {
            throw new IllegalArgumentException("Group ID cannot be null");
        }

        GroupEntity existing = groupRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Group", dto.getId()));

        // Проверяем уникальность названия
        if (!existing.getName().equals(dto.getName()) && groupRepository.existsByName(dto.getName())) {
            throw new ConflictException("Group with name '" + dto.getName() + "' already exists");
        }

        existing.setName(dto.getName());

        // Обновляем преподавателя
        if (dto.getTeacherId() != null) {
            TeacherEntity teacher = teacherRepository.findById(dto.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher", dto.getTeacherId()));
            existing.setTeacher(teacher);
        } else {
            existing.setTeacher(null);
        }

        GroupEntity updated = groupRepository.save(existing);
        return groupMapper.toDto(updated);
    }

    // ---------- УДАЛЕНИЕ ГРУППЫ ----------
    @Transactional
    public void deleteGroup(Long id) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete groups");
        }

        if (!groupRepository.existsById(id)) {
            throw new ResourceNotFoundException("Group", id);
        }

        // Удаляем все назначения преподавателей на эту группу
        assignationRepository.deleteByGroupId(id);

        groupRepository.deleteById(id);
    }
}