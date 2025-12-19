package cz.kuzna.farm.demo.animal;

import cz.kuzna.farm.demo.adapter.jpa.animal.adapter.AnimalJpaRepositoryAdapter;
import cz.kuzna.farm.demo.adapter.jpa.animal.repository.AnimalJpaRepository;
import cz.kuzna.farm.demo.core.animal.domain.AnimalSpecies;
import cz.kuzna.farm.demo.rest.animal.model.Animal;
import cz.kuzna.farm.demo.rest.animal.model.BreedingRequest;
import cz.kuzna.farm.demo.rest.animal.model.SpeciesRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BreedAnimalIntegrationTest extends BaseAnimalIntegrationTest {

    @Autowired
    private AnimalJpaRepositoryAdapter animalJpaRepositoryAdapter;

    @Autowired
    private AnimalJpaRepository animalJpaRepository;

    @AfterEach
    void afterEach() {

        animalJpaRepository.deleteAll();
    }

    @Test
    void shouldBreedAnimals_ifBothParentsMeetRequirements() {

        var parent1 = createAnimal("Bětuška", SpeciesRequest.COW, 5);
        var parent2 = createAnimal("Růženka", SpeciesRequest.COW, 6);

        var breedingRequest = new BreedingRequest()
            .partnerId(parent2.getExternalId());

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", parent1.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBody()
            .jsonPath("$.id")
            .exists()
            .jsonPath("$.name")
            .isEqualTo(parent1.getName() + "-" + parent2.getName())
            .jsonPath("$.species")
            .isEqualTo(parent1.getSpecies().name())
            .jsonPath("$.age")
            .isEqualTo(0)
            .jsonPath("$.createdAt")
            .exists();
    }

    @Test
    void shouldFailToBreed_ifSpeciesMismatch() {

        var cow = createAnimal("Bětuška", SpeciesRequest.COW, 5);
        var horse = createAnimal("Zrzek", SpeciesRequest.HORSE, 6);

        var breedingRequest = new BreedingRequest()
            .partnerId(horse.getExternalId());

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", cow.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.BAD_REQUEST)
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("SPECIES_MISMATCH")
            .jsonPath("$.message")
            .isEqualTo("Animals must be of the same species to breed");
    }

    @Test
    void shouldFailToBreed_ifFirstPartnerBelowMinimumAge() {

        var youngAnimal = createAnimal("Mladá", SpeciesRequest.COW, 1);
        var adultAnimal = createAnimal("Stará", SpeciesRequest.COW, 5);

        var breedingRequest = new BreedingRequest()
            .partnerId(adultAnimal.getExternalId());

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", youngAnimal.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.BAD_REQUEST)
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("MIN_AGE_NOT_MET")
            .jsonPath("$.message")
            .isEqualTo("One or both parents are below the minimum age limit of 2 years");
    }

    @Test
    void shouldFailToBreed_ifSecondPartnerBelowMinimumAge() {

        var adultAnimal = createAnimal("Stará", SpeciesRequest.COW, 5);
        var youngAnimal = createAnimal("Mladá", SpeciesRequest.COW, 1);

        var breedingRequest = new BreedingRequest()
            .partnerId(youngAnimal.getExternalId());

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", adultAnimal.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.BAD_REQUEST)
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("MIN_AGE_NOT_MET")
            .jsonPath("$.message")
            .isEqualTo("One or both parents are below the minimum age limit of 2 years");
    }

    @Test
    void shouldFailToBreed_ifBothParentsBelowMinimumAge() {

        var youngAnimal1 = createAnimal("Mladá1", SpeciesRequest.COW, 1);
        var youngAnimal2 = createAnimal("Mladá2", SpeciesRequest.COW, 2);

        var breedingRequest = new BreedingRequest()
            .partnerId(youngAnimal2.getExternalId());

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", youngAnimal1.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.BAD_REQUEST)
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("MIN_AGE_NOT_MET")
            .jsonPath("$.message")
            .isEqualTo("One or both parents are below the minimum age limit of 2 years");
    }

    @Test
    void shouldFailToBreed_ifFirstPartnerNotFound() {

        var animal = createAnimal("Bětuška", SpeciesRequest.COW, 5);
        var nonExistentId = UUID.randomUUID();

        var breedingRequest = new BreedingRequest()
            .partnerId(animal.getExternalId());

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", nonExistentId)
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .isNotFound()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("NOT_FOUND")
            .jsonPath("$.message")
            .exists();
    }

    @Test
    void shouldFailToBreed_ifSecondPartnerNotFound() {

        var animal = createAnimal("Bětuška", SpeciesRequest.COW, 5);
        var nonExistentId = UUID.randomUUID();

        var breedingRequest = new BreedingRequest()
            .partnerId(nonExistentId);

        restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", animal.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .isNotFound()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("NOT_FOUND")
            .jsonPath("$.message")
            .exists();
    }

    @Test
    void shouldBreedMultipleOffspring_fromSameParents() {

        var parent1 = createAnimal("Bětuška", SpeciesRequest.COW, 5);
        var parent2 = createAnimal("Růženka", SpeciesRequest.COW, 6);

        var breedingRequest = new BreedingRequest()
            .partnerId(parent2.getExternalId());

        var offspring1 = restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", parent1.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBody(Animal.class)
            .returnResult()
            .getResponseBody();

        var offspring2 = restTestClient.post()
            .uri("/api/v1/animals/{id}/breed", parent1.getExternalId())
            .body(breedingRequest)
            .exchange()
            .expectStatus()
            .is2xxSuccessful()
            .expectBody(Animal.class)
            .returnResult()
            .getResponseBody();

        assertThat(offspring1).isNotNull();
        assertThat(offspring2).isNotNull();
        assertThat(offspring1.getName()).isEqualTo(offspring2.getName());
        assertThat(offspring1.getId()).isNotEqualTo(offspring2.getId());
    }

    private cz.kuzna.farm.demo.core.animal.domain.Animal createAnimal(String name, SpeciesRequest species, Integer age) {

        var animal = cz.kuzna.farm.demo.core.animal.domain.Animal.builder()
            .externalId(UUID.randomUUID())
            .name(name)
            .species(AnimalSpecies.valueOf(species.getValue()))
            .age(age)
            .build();

        return animalJpaRepositoryAdapter.create(animal);
    }
}
