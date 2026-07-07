package dev.vorstu.repository;

import dev.vorstu.entities.AssignationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssignationRepository extends JpaRepository<AssignationEntity, Long> {
    void deleteByGroupId(Long groupId);
    void deleteByTeacherId(Long teacherId);
    Optional<AssignationEntity> findByGroupIdAndTeacherId(Long groupId, Long teacherId);
    Optional<AssignationEntity> findByGroupId(Long groupId);
    Optional<AssignationEntity> findByTeacherId(Long teacherId);
    boolean existsByGroupIdAndTeacherId(Long groupId, Long teacherId);
    void deleteByGroupIdAndTeacherId(Long groupId, Long teacherId);
}