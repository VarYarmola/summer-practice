package dev.vorstu.mapping;

import dev.vorstu.dto.UserDto;
import dev.vorstu.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(UserEntity user);

    UserEntity toEntity(UserDto userDto);
}