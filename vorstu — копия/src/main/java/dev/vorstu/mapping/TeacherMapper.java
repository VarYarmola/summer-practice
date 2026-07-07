package dev.vorstu.mapping;

import dev.vorstu.dto.Teacher;
import dev.vorstu.entities.TeacherEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TeacherMapper {
    Teacher toDto(TeacherEntity teacherEntity);
    TeacherEntity toEntity(Teacher teacher);
}
