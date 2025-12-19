package cz.kuzna.farm.demo.adapter.jpa.animal.mapper;

import cz.kuzna.farm.demo.adapter.jpa.animal.entity.AnimalEntity;
import cz.kuzna.farm.demo.core.animal.domain.Animal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface Animal2AnimalEntityMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AnimalEntity map(Animal animal);
}
