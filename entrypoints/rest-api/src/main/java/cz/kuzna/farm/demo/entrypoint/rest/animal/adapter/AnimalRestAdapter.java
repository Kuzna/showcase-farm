package cz.kuzna.farm.demo.entrypoint.rest.animal.adapter;

import cz.kuzna.farm.demo.core.animal.domain.AnimalFilter;
import cz.kuzna.farm.demo.core.animal.domain.AnimalSpecies;
import cz.kuzna.farm.demo.core.animal.domain.BreedAnimalInput;
import cz.kuzna.farm.demo.core.animal.usecase.BreedAnimalUseCase;
import cz.kuzna.farm.demo.core.animal.usecase.CreateAnimalUseCase;
import cz.kuzna.farm.demo.core.animal.usecase.ListAnimalUseCase;
import cz.kuzna.farm.demo.entrypoint.rest.animal.mapper.Animal2AnimalDtoMapper;
import cz.kuzna.farm.demo.entrypoint.rest.animal.mapper.AnimalCreateRequest2AnimalMapper;
import cz.kuzna.farm.demo.rest.animal.model.Animal;
import cz.kuzna.farm.demo.rest.animal.model.AnimalCreateRequest;
import cz.kuzna.farm.demo.rest.animal.model.AnimalListResponse;
import cz.kuzna.farm.demo.rest.animal.model.BreedingRequest;
import cz.kuzna.farm.demo.rest.animal.model.SpeciesRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@RequiredArgsConstructor
@Component
public class AnimalRestAdapter {

    private final CreateAnimalUseCase createAnimalUseCase;
    private final ListAnimalUseCase listAnimalUseCase;
    private final AnimalCreateRequest2AnimalMapper animalCreateRequest2AnimalMapper;
    private final Animal2AnimalDtoMapper animal2AnimalDtoMapper;
    private final BreedAnimalUseCase breedAnimalUseCase;

    public Animal createAnimal(AnimalCreateRequest animalCreateRequest) {

        var createAnimalInput = animalCreateRequest2AnimalMapper.map(animalCreateRequest);
        var animal = createAnimalUseCase.execute(createAnimalInput);

        return animal2AnimalDtoMapper.map(animal);
    }

    public AnimalListResponse listAnimals(SpeciesRequest species, String name, Integer minAge, Integer maxAge) {

        var animalSpecies = species != null ? AnimalSpecies.valueOf(species.getValue()) : null;

        var animalFilter = AnimalFilter.builder()
            .name(name)
            .minAge(minAge)
            .maxAge(maxAge)
            .species(animalSpecies)
            .build();

        var animals = listAnimalUseCase.execute(animalFilter);

        var animalDtos = animals.stream()
            .map(animal2AnimalDtoMapper::map)
            .toList();

        return new AnimalListResponse(animalDtos);
    }

    public Animal breedAnimal(UUID firstPartnerId, BreedingRequest breedingRequest) {

        var breedAnimalInput = BreedAnimalInput.builder()
            .firstPartnerExternalId(firstPartnerId)
            .secondPartnerExternalId(breedingRequest.getPartnerId())
            .build();

        var animal = breedAnimalUseCase.execute(breedAnimalInput);

        return animal2AnimalDtoMapper.map(animal);
    }

}
