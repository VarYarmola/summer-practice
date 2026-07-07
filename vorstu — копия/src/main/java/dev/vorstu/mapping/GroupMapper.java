package dev.vorstu.mapping;

import dev.vorstu.dto.Group;
import dev.vorstu.entities.GroupEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GroupMapper {

    @Mapping(target = "teacherId", source = "teacher.id")
    Group toDto(GroupEntity entity);

    @Mapping(target = "teacher", ignore = true)
    GroupEntity toEntity(Group student);
}
