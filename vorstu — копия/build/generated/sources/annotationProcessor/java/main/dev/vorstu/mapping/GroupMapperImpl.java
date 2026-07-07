package dev.vorstu.mapping;

import dev.vorstu.dto.Group;
import dev.vorstu.entities.GroupEntity;
import dev.vorstu.entities.TeacherEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-08T17:58:44+0400",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class GroupMapperImpl implements GroupMapper {

    @Override
    public Group toDto(GroupEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Group group = new Group();

        group.setTeacherId( entityTeacherId( entity ) );
        group.setId( entity.getId() );
        group.setName( entity.getName() );

        return group;
    }

    @Override
    public GroupEntity toEntity(Group student) {
        if ( student == null ) {
            return null;
        }

        GroupEntity groupEntity = new GroupEntity();

        groupEntity.setId( student.getId() );
        groupEntity.setName( student.getName() );

        return groupEntity;
    }

    private Long entityTeacherId(GroupEntity groupEntity) {
        if ( groupEntity == null ) {
            return null;
        }
        TeacherEntity teacher = groupEntity.getTeacher();
        if ( teacher == null ) {
            return null;
        }
        Long id = teacher.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
