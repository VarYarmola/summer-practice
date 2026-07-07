package dev.vorstu.scheduler;

import dev.vorstu.entities.RegistrationRequestEntity;
import dev.vorstu.entities.RegistrationStatus;
import dev.vorstu.repository.RegistrationRequestRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class RegistrationCleanupScheduler {

    private final RegistrationRequestRepository requestRepository;

    public RegistrationCleanupScheduler(RegistrationRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Scheduled(cron = "0 0 * * * *") // каждый час
    @Transactional
    public void cleanupExpiredRequests() {
        List<RegistrationRequestEntity> expired = requestRepository
                .findByStatusAndExpiryDateBefore(RegistrationStatus.PENDING, LocalDateTime.now());

        for (RegistrationRequestEntity request : expired) {
            request.setStatus(RegistrationStatus.EXPIRED);
            requestRepository.save(request);
        }

        if (!expired.isEmpty()) {
            System.out.println("Cleaned up " + expired.size() + " expired registration requests");
        }
    }
}