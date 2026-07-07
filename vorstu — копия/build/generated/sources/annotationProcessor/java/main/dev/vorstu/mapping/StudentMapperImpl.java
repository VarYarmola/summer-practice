package dev.vorstu.mapping;

import dev.vorstu.dto.Student;
import dev.vorstu.entities.StudentEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-08T17:58:44+0400",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class StudentMapperImpl implements StudentMapper {

    @Override
    public Student toDto(StudentEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Student student = new Student();

        student.setGroupId( entity.getGroupId() );
        student.setId( entity.getId() );
        student.setFio( entity.getFio() );
        student.setPhoneNumber( entity.getPhoneNumber() );
        student.setEmail( entity.getEmail() );

        return student;
    }

    @Override
    public StudentEntity toEntity(Student student) {
        if ( student == null ) {
            return null;
        }

        StudentEntity studentEntity = new StudentEntity();

        studentEntity.setId( student.getId() );
        studentEntity.setFio( student.getFio() );
        studentEntity.setGroupId( student.getGroupId() );
        studentEntity.setPhoneNumber( student.getPhoneNumber() );
        studentEntity.setEmail( student.getEmail() );

        return studentEntity;
    }
}
