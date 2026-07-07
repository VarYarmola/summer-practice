package dev.vorstu.mapping;

import dev.vorstu.dto.Student;
import dev.vorstu.entities.StudentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "groupId", source = "groupId")
    Student toDto(StudentEntity entity);

    @Mapping(target = "group", ignore = true)
    StudentEntity toEntity(Student student);
}
