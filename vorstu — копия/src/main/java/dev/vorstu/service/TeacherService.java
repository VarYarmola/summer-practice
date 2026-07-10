package dev.vorstu.service;

import dev.vorstu.dto.Teacher;
import dev.vorstu.entities.Role;
import dev.vorstu.entities.TeacherEntity;
import dev.vorstu.entities.UserEntity;
import dev.vorstu.exceptions.AccessDeniedException;
import dev.vorstu.exceptions.ConflictException;
import dev.vorstu.exceptions.ResourceNotFoundException;
import dev.vorstu.mapping.TeacherMapper;
import dev.vorstu.repository.TeacherRepository;
import dev.vorstu.repository.UserRepository;
import dev.vorstu.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeacherService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherMapper teacherMapper;
    private final SecurityUtil securityUtil;

    public TeacherService(TeacherRepository teacherRepository,
                          TeacherMapper teacherMapper,
                          SecurityUtil securityUtil,
                          UserRepository userRepository) {
        this.teacherRepository = teacherRepository;
        this.teacherMapper = teacherMapper;
        this.securityUtil = securityUtil;
        this.userRepository = userRepository;
    }

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll()
                .stream()
                .map(teacherMapper::toDto)
                .collect(Collectors.toList());
    }

    public Teacher getTeacherById(Long id) {
        return teacherRepository.findById(id)
                .map(teacherMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", id));
    }

    public Teacher createTeacher(Teacher dto) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can create a teacher");
        }

        // Проверяем, что email не занят
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        TeacherEntity entity = teacherMapper.toEntity(dto);
        TeacherEntity saved = teacherRepository.save(entity);
        return teacherMapper.toDto(saved);
    }

    public Teacher updateTeacher(Teacher dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Teacher ID cannot be null");
        }

        UserEntity currentUser = securityUtil.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return updateTeacherInternal(dto);
        } else if (currentUser.getRole() == Role.TEACHER) {
            Long teacherId = currentUser.getEntityId();
            if (!dto.getId().equals(teacherId)) {
                throw new AccessDeniedException("You can only edit your own profile");
            }
            return updateTeacherInternal(dto);
        } else {
            throw new AccessDeniedException("Only admin or teacher can update teacher profiles");
        }
    }

    private Teacher updateTeacherInternal(Teacher dto) {
        TeacherEntity existing = teacherRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", dto.getId()));

        // Проверяем, что email не занят другим пользователем
        if (!existing.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        existing.setFio(dto.getFio());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setEmail(dto.getEmail());

        TeacherEntity updated = teacherRepository.save(existing);
        return teacherMapper.toDto(updated);
    }

    @Transactional
    public void deleteTeacher(Long id) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete a teacher");
        }

        TeacherEntity teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", id));

        userRepository.findByEntityIdAndRole(id, Role.TEACHER)
                .ifPresent(userRepository::delete);

        // ❌ Убираем дублирующую строку
        // userRepository.deleteByEntityId(id);

        teacherRepository.delete(teacher);
    }
}