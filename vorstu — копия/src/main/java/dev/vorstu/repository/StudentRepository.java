package dev.vorstu.repository;

import dev.vorstu.entities.StudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<StudentEntity, Long> {
    List<StudentEntity> findByGroupId(Long groupID);

    @Query("SELECT s FROM StudentEntity s WHERE s.group.teacher.id = :teacherId")
    List<StudentEntity> findByTeacherId(@Param("teacherId") Long teacherId);

    @Query("SELECT COUNT(s) > 0 FROM StudentEntity s WHERE s.id = :studentId AND s.group.teacher.id = :teacherId")
    boolean isStudentInTeacherGroups(@Param("studentId") Long studentId, @Param("teacherId") Long teacherId);
}
