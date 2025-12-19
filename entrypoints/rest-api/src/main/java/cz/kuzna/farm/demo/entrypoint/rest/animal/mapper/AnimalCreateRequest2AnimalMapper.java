package cz.kuzna.farm.demo.entrypoint.rest.animal.mapper;

import cz.kuzna.farm.demo.core.animal.domain.CreateAnimalInput;
import cz.kuzna.farm.demo.rest.animal.model.AnimalCreateRequest;
import org.mapstruct.Mapper;

@Mapper
public interface AnimalCreateRequest2AnimalMapper {

    CreateAnimalInput map(AnimalCreateRequest request);
}
