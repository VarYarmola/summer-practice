package dev.vorstu.service;

import dev.vorstu.dto.Admin;
import dev.vorstu.entities.AdminEntity;
import dev.vorstu.entities.Role;
import dev.vorstu.entities.UserEntity;
import dev.vorstu.exceptions.AccessDeniedException;
import dev.vorstu.exceptions.ConflictException;
import dev.vorstu.exceptions.ResourceNotFoundException;
import dev.vorstu.mapping.AdminMapper;
import dev.vorstu.repository.AdminRepository;
import dev.vorstu.repository.UserRepository;
import dev.vorstu.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final AdminMapper adminMapper;
    private final SecurityUtil securityUtil;
    private final UserRepository userRepository;

    public AdminService(AdminRepository adminRepository,
                        AdminMapper adminMapper,
                        SecurityUtil securityUtil,
                        UserRepository userRepository) {
        this.adminRepository = adminRepository;
        this.adminMapper = adminMapper;
        this.securityUtil = securityUtil;
        this.userRepository = userRepository;
    }

    public List<Admin> getAllAdmins() {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can view all admins");
        }
        return adminRepository.findAll()
                .stream()
                .map(adminMapper::toDto)
                .collect(Collectors.toList());
    }

    public Admin getAdminById(Long id) {
        return adminRepository.findById(id)
                .map(adminMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", id));
    }

    public Admin createAdmin(Admin dto) {
        // Проверяем, что email не занят
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        AdminEntity entity = adminMapper.toEntity(dto);
        AdminEntity saved = adminRepository.save(entity);
        return adminMapper.toDto(saved);
    }

    public Admin updateAdmin(Admin dto) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can update admin");
        }

        if (dto.getId() == null) {
            throw new IllegalArgumentException("Admin ID cannot be null");
        }

        AdminEntity existing = adminRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin", dto.getId()));

        // Проверяем, что email не занят другим пользователем
        if (!existing.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already registered: " + dto.getEmail());
        }

        existing.setFio(dto.getFio());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setEmail(dto.getEmail());

        AdminEntity updated = adminRepository.save(existing);
        return adminMapper.toDto(updated);
    }

    @Transactional
    public void deleteAdmin(Long id) {
        if (!securityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admin can delete an admin");
        }

        AdminEntity admin = adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", id));

        // Удаляем связанного пользователя
        userRepository.findByEntityIdAndRole(id, Role.ADMIN)
                .ifPresent(userRepository::delete);

        adminRepository.delete(admin);
    }
}