package cz.kuzna.farm.demo.entrypoint.rest.animal.controller;

import cz.kuzna.farm.demo.entrypoint.rest.animal.adapter.AnimalRestAdapter;
import cz.kuzna.farm.demo.entrypoint.rest.animal.domain.RestConstants;
import cz.kuzna.farm.demo.rest.animal.api.AnimalsApi;
import cz.kuzna.farm.demo.rest.animal.model.Animal;
import cz.kuzna.farm.demo.rest.animal.model.AnimalCreateRequest;
import cz.kuzna.farm.demo.rest.animal.model.AnimalListResponse;
import cz.kuzna.farm.demo.rest.animal.model.BreedingRequest;
import cz.kuzna.farm.demo.rest.animal.model.SpeciesRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RequestMapping(value = {RestConstants.V1_REST_API_PATH_PREFIX})
@RestController
@RequiredArgsConstructor
public class AnimalRestController implements AnimalsApi {

    private final AnimalRestAdapter animalRestAdapter;

    @Override
    public ResponseEntity<Animal> createAnimal(AnimalCreateRequest animalCreateRequest) {

        var animal = animalRestAdapter.createAnimal(animalCreateRequest);

        return ResponseEntity.ok(animal);
    }

    @Override
    public ResponseEntity<AnimalListResponse> listAnimals(SpeciesRequest species, String name, Integer minAge, Integer maxAge) {

        var animalListResponse = animalRestAdapter.listAnimals(species, name, minAge, maxAge);

        return ResponseEntity.ok(animalListResponse);
    }

    @Override
    public ResponseEntity<Animal> breedAnimal(UUID mainPartnerId, BreedingRequest breedingRequest) {

        var animal = animalRestAdapter.breedAnimal(mainPartnerId, breedingRequest);

        return ResponseEntity.ok(animal);
    }

}
