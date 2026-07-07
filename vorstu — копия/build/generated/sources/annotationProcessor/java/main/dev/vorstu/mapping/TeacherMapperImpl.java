package dev.vorstu.mapping;

import dev.vorstu.dto.Teacher;
import dev.vorstu.entities.TeacherEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-08T17:58:43+0400",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class TeacherMapperImpl implements TeacherMapper {

    @Override
    public Teacher toDto(TeacherEntity teacherEntity) {
        if ( teacherEntity == null ) {
            return null;
        }

        Teacher teacher = new Teacher();

        teacher.setId( teacherEntity.getId() );
        teacher.setFio( teacherEntity.getFio() );
        teacher.setPhoneNumber( teacherEntity.getPhoneNumber() );
        teacher.setEmail( teacherEntity.getEmail() );

        return teacher;
    }

    @Override
    public TeacherEntity toEntity(Teacher teacher) {
        if ( teacher == null ) {
            return null;
        }

        TeacherEntity teacherEntity = new TeacherEntity();

        teacherEntity.setId( teacher.getId() );
        teacherEntity.setFio( teacher.getFio() );
        teacherEntity.setPhoneNumber( teacher.getPhoneNumber() );
        teacherEntity.setEmail( teacher.getEmail() );

        return teacherEntity;
    }
}
