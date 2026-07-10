package dev.vorstu.service;

import dev.vorstu.dto.Assignation;
import dev.vorstu.entities.AssignationEntity;
import dev.vorstu.entities.GroupEntity;
import dev.vorstu.entities.TeacherEntity;
import dev.vorstu.exceptions.AccessDeniedException;
import dev.vorstu.exceptions.ConflictException;
import dev.vorstu.exceptions.ResourceNotFoundException;
import dev.vorstu.mapping.AssignationMapper;
import dev.vorstu.repository.AssignationRepository;
import dev.vorstu.repository.GroupRepository;
import dev.vorstu.repository.TeacherRepository;
import dev.vorstu.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssignationService {

    private final AssignationRepository assignationRepository;
    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final AssignationMapper assignationMapper;
    private final SecurityUtil securityUtil;

    public AssignationService(AssignationRepository assignationRepository,
                              GroupRepository groupRepository,
                              TeacherRepository teacherRepository,
                              AssignationMapper assignationMapper,
                              SecurityUtil securityUtil) {
        this.assignationRepository = assignationRepository;
        this.groupRepository = groupRepository;
        this.teacherRepository = teacherRepository;
        this.assignationMapper = assignationMapper;
        this.securityUtil = securityUtil;
    }

    // ---------- ПОЛУЧЕНИЕ ВСЕХ НАЗНАЧЕНИЙ ----------
    public List<Assignation> getAllAssignations() {
        return assignationRepository.findAll()
                .stream()
                .map(assignationMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- ПОЛУЧЕНИЕ НАЗНАЧЕНИЙ ПО ГРУППЕ ----------
    public List<Assignation> getAssignationsByGroupId(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group", groupId);
        }
        return assignationRepository.findByGroupId(groupId)
                .stream()
                .map(assignationMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- ПОЛУЧЕНИЕ НАЗНАЧЕНИЙ ПО ПРЕПОДАВАТЕЛЮ ----------
    public List<Assignation> getAssignationsByTeacherId(Long teacherId) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher", teacherId);
        }
        return assignationRepository.findByTeacherId(teacherId)
                .stream()
                .map(assignationMapper::toDto)
                .collect(Collectors.toList());
    }

    // ---------- НАЗНАЧЕНИЕ ПРЕПОДАВАТЕЛЯ НА ГРУППУ ----------
    @Transactional
    public Assignation assignTeacherToGroup(Assignation dto) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can assign teachers to groups");
        }

        // Проверяем, существует ли группа
        GroupEntity group = groupRepository.findById(dto.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group", dto.getGroupId()));

        // Проверяем, существует ли преподаватель
        TeacherEntity teacher = teacherRepository.findById(dto.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", dto.getTeacherId()));

        // Проверяем, существует ли уже такое назначение
        if (assignationRepository.existsByGroupIdAndTeacherId(dto.getGroupId(), dto.getTeacherId())) {
            throw new ConflictException("Teacher already assigned to this group");
        }

        // Создаём назначение
        AssignationEntity entity = new AssignationEntity(group, teacher);
        AssignationEntity saved = assignationRepository.save(entity);

        return assignationMapper.toDto(saved);
    }

    // ---------- УДАЛЕНИЕ НАЗНАЧЕНИЯ ----------
    @Transactional
    public void deleteAssignation(Long groupId, Long teacherId) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete assignments");
        }

        if (!assignationRepository.existsByGroupIdAndTeacherId(groupId, teacherId)) {
            throw new ResourceNotFoundException(
                    "Assignment for group " + groupId + " and teacher " + teacherId
            );
        }

        assignationRepository.deleteByGroupIdAndTeacherId(groupId, teacherId);
    }

    // ---------- УДАЛЕНИЕ ВСЕХ НАЗНАЧЕНИЙ ПРЕПОДАВАТЕЛЯ ----------
    @Transactional
    public void deleteAllAssignationsForTeacher(Long teacherId) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete assignments");
        }

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher", teacherId);
        }

        assignationRepository.deleteByTeacherId(teacherId);
    }

    // ---------- УДАЛЕНИЕ ВСЕХ НАЗНАЧЕНИЙ НА ГРУППУ ----------
    @Transactional
    public void deleteAllAssignationsForGroup(Long groupId) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete assignments");
        }

        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group", groupId);
        }

        assignationRepository.deleteByGroupId(groupId);
    }
}