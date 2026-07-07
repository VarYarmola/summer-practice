package dev.vorstu.mapping;

import dev.vorstu.dto.Admin;
import dev.vorstu.entities.AdminEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AdminMapper {
    Admin toDto(AdminEntity entity);
    AdminEntity toEntity(Admin admin);
}
