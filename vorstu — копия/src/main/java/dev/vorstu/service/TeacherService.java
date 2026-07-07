package dev.vorstu.service;

import dev.vorstu.dto.Teacher;
import dev.vorstu.entities.Role;
import dev.vorstu.entities.TeacherEntity;
import dev.vorstu.entities.UserEntity;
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
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
    }

    public Teacher createTeacher(Teacher dto) {
        if (!securityUtil.isAdmin()) {
            throw new RuntimeException("Only admin can create a teacher");
        }

        TeacherEntity entity = teacherMapper.toEntity(dto);
        TeacherEntity saved = teacherRepository.save(entity);
        return teacherMapper.toDto(saved);
    }

    public Teacher updateTeacher(Teacher dto) {
        if (dto.getId() == null) {
            throw new RuntimeException("ID cannot be null");
        }

        UserEntity currentUser = securityUtil.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return updateTeacherInternal(dto);
        } else if (currentUser.getRole() == Role.TEACHER) {
            Long teacherId = currentUser.getEntityId();
            if (!dto.getId().equals(teacherId)) {
                throw new RuntimeException("You can only edit your own profile");
            }
            return updateTeacherInternal(dto);
        } else {
            throw new RuntimeException("Only admin or teacher can update teacher profiles");
        }
    }

    private Teacher updateTeacherInternal(Teacher dto) {
        TeacherEntity existing = teacherRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        existing.setFio(dto.getFio());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setEmail(dto.getEmail());

        TeacherEntity updated = teacherRepository.save(existing);
        return teacherMapper.toDto(updated);
    }

    @Transactional
    public void deleteTeacher(Long id) {
        UserEntity currentUser = securityUtil.getCurrentUser();

        if (!securityUtil.isAdmin()) {
            throw new RuntimeException("Only admin can delete a teacher");
        }

        TeacherEntity teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        userRepository.findByEntityIdAndRole(id, Role.TEACHER)
                .ifPresent(userRepository::delete);

        userRepository.deleteByEntityId(id);
        teacherRepository.delete(teacher);
    }
}