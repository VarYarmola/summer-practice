package dev.vorstu.repository;

import dev.vorstu.entities.Role;
import dev.vorstu.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<UserEntity> findByEntityIdAndRole(Long entityId, Role role);
    Optional<UserEntity> findByRefreshToken(String refreshToken);
    Optional<UserEntity> deleteByEntityId(Long id);
}