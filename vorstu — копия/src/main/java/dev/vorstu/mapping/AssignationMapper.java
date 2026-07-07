package dev.vorstu.mapping;

import dev.vorstu.dto.Assignation;
import dev.vorstu.entities.AssignationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AssignationMapper {
    Assignation toDto(AssignationEntity assignationEntity);

    AssignationEntity toEntity(Assignation assignation);
}
