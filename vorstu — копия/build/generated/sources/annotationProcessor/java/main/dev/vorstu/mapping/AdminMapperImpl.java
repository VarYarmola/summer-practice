package dev.vorstu.mapping;

import dev.vorstu.dto.Admin;
import dev.vorstu.entities.AdminEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-08T17:58:44+0400",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class AdminMapperImpl implements AdminMapper {

    @Override
    public Admin toDto(AdminEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Admin admin = new Admin();

        admin.setId( entity.getId() );
        admin.setFio( entity.getFio() );
        admin.setPhoneNumber( entity.getPhoneNumber() );
        admin.setEmail( entity.getEmail() );

        return admin;
    }

    @Override
    public AdminEntity toEntity(Admin admin) {
        if ( admin == null ) {
            return null;
        }

        AdminEntity adminEntity = new AdminEntity();

        adminEntity.setId( admin.getId() );
        adminEntity.setFio( admin.getFio() );
        adminEntity.setPhoneNumber( admin.getPhoneNumber() );
        adminEntity.setEmail( admin.getEmail() );

        return adminEntity;
    }
}
