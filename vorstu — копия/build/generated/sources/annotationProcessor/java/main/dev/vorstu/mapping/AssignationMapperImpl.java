package dev.vorstu.mapping;

import dev.vorstu.dto.Assignation;
import dev.vorstu.entities.AssignationEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-08T17:58:44+0400",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class AssignationMapperImpl implements AssignationMapper {

    @Override
    public Assignation toDto(AssignationEntity assignationEntity) {
        if ( assignationEntity == null ) {
            return null;
        }

        Assignation assignation = new Assignation();

        return assignation;
    }

    @Override
    public AssignationEntity toEntity(Assignation assignation) {
        if ( assignation == null ) {
            return null;
        }

        AssignationEntity assignationEntity = new AssignationEntity();

        return assignationEntity;
    }
}
