package cz.kuzna.farm.demo.animal;

import cz.kuzna.farm.demo.adapter.jpa.animal.adapter.AnimalJpaRepositoryAdapter;
import cz.kuzna.farm.demo.adapter.jpa.animal.repository.AnimalJpaRepository;
import cz.kuzna.farm.demo.rest.animal.model.Animal;
import cz.kuzna.farm.demo.rest.animal.model.AnimalCreateRequest;
import cz.kuzna.farm.demo.rest.animal.model.SpeciesRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CreateAnimalIntegrationTest extends BaseAnimalIntegrationTest {

    @Autowired
    private AnimalJpaRepositoryAdapter animalJpaRepositoryAdapter;

    @Autowired
    private AnimalJpaRepository animalJpaRepository;

    @AfterEach
    void afterEach() {

        animalJpaRepository.deleteAll();
    }

    @Test
    void shouldCreateAnimal_withAllFields() {

        var request = new AnimalCreateRequest()
            .name("Bětuška")
            .species(SpeciesRequest.COW)
            .age(4);

        var animalDto = restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(Animal.class)
            .returnResult()
            .getResponseBody();

        assertThat(animalDto).isNotNull();
        assertThat(animalDto.getId()).isNotNull();
        assertThat(animalDto.getName()).isEqualTo(request.getName());
        assertThat(animalDto.getAge()).isEqualTo(request.getAge());
        assertThat(animalDto.getSpecies()).isEqualTo(request.getSpecies().name());
        assertThat(animalDto.getCreatedAt()).isNotNull();

        assertAnimalInStorageVsRequest(animalDto.getId(), request);
    }

    @Test
    void shouldNotCreateAnimal_withoutAge() {

        var request = new AnimalCreateRequest()
            .name("Kvočna")
            .species(SpeciesRequest.RABBIT);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("FIELD_INVALID");
    }

    @Test
    void shouldCreateAnimals_withDifferentSpecies() {

        var cowRequest = new AnimalCreateRequest()
            .name("Kráva")
            .species(SpeciesRequest.COW)
            .age(5);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(cowRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .exists()
            .jsonPath("$.name")
            .isEqualTo(cowRequest.getName())
            .jsonPath("$.age")
            .isEqualTo(cowRequest.getAge())
            .jsonPath("$.species")
            .isEqualTo(cowRequest.getSpecies().name())
            .jsonPath("$.createdAt")
            .exists();

        var horseRequest = new AnimalCreateRequest()
            .name("Kůň")
            .species(SpeciesRequest.HORSE)
            .age(7);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(horseRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .exists()
            .jsonPath("$.name")
            .isEqualTo(horseRequest.getName())
            .jsonPath("$.age")
            .isEqualTo(horseRequest.getAge())
            .jsonPath("$.species")
            .isEqualTo(horseRequest.getSpecies().name())
            .jsonPath("$.createdAt")
            .exists();

        var rabbitRequest = new AnimalCreateRequest()
            .name("Králík")
            .species(SpeciesRequest.RABBIT)
            .age(2);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(rabbitRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .exists()
            .jsonPath("$.name")
            .isEqualTo(rabbitRequest.getName())
            .jsonPath("$.age")
            .isEqualTo(rabbitRequest.getAge())
            .jsonPath("$.species")
            .isEqualTo(rabbitRequest.getSpecies().name())
            .jsonPath("$.createdAt")
            .exists();

        var pigRequest = new AnimalCreateRequest()
            .name("Prase")
            .species(SpeciesRequest.PIG)
            .age(3);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(pigRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.id")
            .exists()
            .jsonPath("$.name")
            .isEqualTo(pigRequest.getName())
            .jsonPath("$.age")
            .isEqualTo(pigRequest.getAge())
            .jsonPath("$.species")
            .isEqualTo(pigRequest.getSpecies().name())
            .jsonPath("$.createdAt")
            .exists();
    }

    @Test
    void shouldFailToCreateAnimal_withoutName() {

        var request = new AnimalCreateRequest()
            .species(SpeciesRequest.COW)
            .age(4);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("FIELD_INVALID")
            .jsonPath("$.message")
            .exists();
    }

    @Test
    void shouldFailToCreateAnimal_withEmptyName() {

        var request = new AnimalCreateRequest()
            .name("")
            .species(SpeciesRequest.COW)
            .age(4);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("FIELD_INVALID")
            .jsonPath("$.message")
            .exists();
    }

    @Test
    void shouldFailToCreateAnimal_withBlankName() {

        var request = new AnimalCreateRequest()
            .name("   ")
            .species(SpeciesRequest.COW)
            .age(4);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.BAD_REQUEST)
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("FIELD_INVALID")
            .jsonPath("$.message")
            .isEqualTo("Animal name cannot be empty");
    }

    @Test
    void shouldFailToCreateAnimal_withoutSpecies() {

        var request = new AnimalCreateRequest()
            .name("Test Animal")
            .age(4);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("FIELD_INVALID")
            .jsonPath("$.message")
            .exists();
    }

    @Test
    void shouldFailToCreateAnimal_withNegativeAge() {

        var request = new AnimalCreateRequest()
            .name("Invalid Animal")
            .species(SpeciesRequest.HORSE)
            .age(-1);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest()
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("FIELD_INVALID")
            .jsonPath("$.message")
            .exists();
    }

    @Test
    void shouldFailToCreateAnimal_withDuplicateName() {

        var firstRequest = new AnimalCreateRequest()
            .name("Jedinečné Jméno")
            .species(SpeciesRequest.COW)
            .age(4);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(firstRequest)
            .exchange()
            .expectStatus()
            .isOk();

        var secondRequest = new AnimalCreateRequest()
            .name("Jedinečné Jméno")
            .species(SpeciesRequest.HORSE)
            .age(5);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(secondRequest)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.BAD_REQUEST)
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("ALREADY_EXISTS")
            .jsonPath("$.message")
            .isEqualTo("Animal name already exists");
    }

    @Test
    void shouldCreateAnimal_withUnicodeCharactersInName() {

        var request = new AnimalCreateRequest()
            .name("Животное 動物 🐄")
            .species(SpeciesRequest.COW)
            .age(4);

        restTestClient.post()
            .uri("/api/v1/animals")
            .body(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.name")
            .isEqualTo("Животное 動物 🐄");
    }

    private void assertAnimalInStorageVsRequest(UUID createdAnimalId, AnimalCreateRequest expectedValues) {

        var createdAnimal = animalJpaRepositoryAdapter.getByExternalId(createdAnimalId).orElseThrow();

        assertThat(createdAnimal.getExternalId()).isNotNull();
        assertThat(createdAnimal.getName()).isEqualTo(expectedValues.getName());
        assertThat(createdAnimal.getAge()).isEqualTo(expectedValues.getAge());
        assertThat(createdAnimal.getSpecies().name()).isEqualTo(expectedValues.getSpecies().name());
        assertThat(createdAnimal.getCreatedAt()).isNotNull();
    }
}
