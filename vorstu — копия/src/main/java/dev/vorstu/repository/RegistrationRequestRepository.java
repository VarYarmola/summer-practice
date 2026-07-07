package dev.vorstu.repository;

import dev.vorstu.entities.RegistrationRequestEntity;
import dev.vorstu.entities.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRequestRepository extends JpaRepository<RegistrationRequestEntity, Long> {

    Optional<RegistrationRequestEntity> findByConfirmationToken(String token);

    Optional<RegistrationRequestEntity> findByEmail(String email);

    List<RegistrationRequestEntity> findByStatusAndExpiryDateBefore(RegistrationStatus status, LocalDateTime date);

    boolean existsByEmailAndStatus(String email, RegistrationStatus status);
}