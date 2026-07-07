package dev.vorstu.repository;

import dev.vorstu.entities.GroupEntity;
import dev.vorstu.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<GroupEntity, Long> {
    Optional<GroupEntity> findByName(String name);
    boolean existsByName(String name);
}
