package cz.kuzna.farm.demo.entrypoint.rest.animal.mapper;

import cz.kuzna.farm.demo.core.animal.domain.Animal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface Animal2AnimalDtoMapper {

    @Mapping(target = "id", source = "externalId")
    cz.kuzna.farm.demo.rest.animal.model.Animal map(Animal animal);
}
