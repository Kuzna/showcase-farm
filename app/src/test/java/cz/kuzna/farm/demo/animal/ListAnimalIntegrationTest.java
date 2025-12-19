package cz.kuzna.farm.demo.animal;

import cz.kuzna.farm.demo.adapter.jpa.animal.adapter.AnimalJpaRepositoryAdapter;
import cz.kuzna.farm.demo.adapter.jpa.animal.repository.AnimalJpaRepository;
import cz.kuzna.farm.demo.core.animal.domain.AnimalSpecies;
import cz.kuzna.farm.demo.rest.animal.model.SpeciesRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.json.JsonCompareMode;

import java.util.UUID;

class ListAnimalIntegrationTest extends BaseAnimalIntegrationTest {

    @Autowired
    private AnimalJpaRepositoryAdapter animalJpaRepositoryAdapter;

    @Autowired
    private AnimalJpaRepository animalJpaRepository;

    @BeforeEach
    void setUp() {

        createAnimal("Bětuška", SpeciesRequest.COW, 4);
        createAnimal("Růženka", SpeciesRequest.COW, 6);
        createAnimal("Zrzek", SpeciesRequest.HORSE, 3);
        createAnimal("Hnědák", SpeciesRequest.HORSE, 8);
        createAnimal("Bunny", SpeciesRequest.RABBIT, 5);
        createAnimal("Králík", SpeciesRequest.RABBIT, 2);
    }

    @AfterEach
    void afterEach() {

        animalJpaRepository.deleteAll();
    }

    @Test
    void shouldListAllAnimals_withoutFilters() {

        var expectedResponse = readFileContent("expected_response/animal/list_animal_all_expected_response.json");

        restTestClient.get()
            .uri("/api/v1/animals")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .json(expectedResponse, JsonCompareMode.LENIENT);
    }

    @CsvSource({"RABBIT", "HORSE", "COW"})
    @ParameterizedTest(name = "shouldFilterAnimalsBySpecies_{0}")
    void shouldFilterAnimalsBySpecies_ifSuccess(AnimalSpecies animalSpecies) {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("species", animalSpecies.name())
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(2)
            .jsonPath("$.items[0].species")
            .isEqualTo(animalSpecies.name())
            .jsonPath("$.items[1].species")
            .isEqualTo(animalSpecies.name());
    }

    @Test
    void shouldFilterAnimalsByName_exactMatch() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("name", "Bětuška")
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(1)
            .jsonPath("$.items[0].name")
            .isEqualTo("Bětuška");
    }

    @Test
    void shouldFilterAnimalsByName_partialMatch() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("name", "ka")
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(2)
            .jsonPath("$.items[0].name")
            .isEqualTo("Bětuška")
            .jsonPath("$.items[1].name")
            .isEqualTo("Růženka");
    }

    @Test
    void shouldFilterAnimalsByMinAge() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("min-age", 5)
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(3)
            .jsonPath("$.items[0].name")
            .isEqualTo("Růženka")
            .jsonPath("$.items[1].name")
            .isEqualTo("Hnědák");
    }

    @Test
    void shouldFilterAnimalsByMaxAge() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("max-age", 4)
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(2)
            .jsonPath("$.items[0].name")
            .isEqualTo("Zrzek")
            .jsonPath("$.items[1].name")
            .isEqualTo("Králík");
    }

    @Test
    void shouldFilterAnimalsByAgeRange() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("min-age", 3)
                    .queryParam("max-age", 6)
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(3)
            .jsonPath("$.items[0].name")
            .isEqualTo("Bětuška")
            .jsonPath("$.items[1].name")
            .isEqualTo("Zrzek")
            .jsonPath("$.items[2].name")
            .isEqualTo("Bunny");
    }

    @Test
    void shouldFilterAnimalsBySpeciesAndAge() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("species", "COW")
                    .queryParam("min-age", 5)
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(1)
            .jsonPath("$.items[0].name")
            .isEqualTo("Růženka");
    }

    @Test
    void shouldFilterAnimalsBySpeciesNameAndAge() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("species", "HORSE")
                    .queryParam("name", "Hnědák")
                    .queryParam("min-age", 7)
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(1)
            .jsonPath("$.items[0].name")
            .isEqualTo("Hnědák")
            .jsonPath("$.items[0].age")
            .isEqualTo(8);
    }

    @Test
    void shouldReturnEmptyList_whenNoAnimalsMatchFilter() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("species", "COW")
                    .queryParam("min-age", 100)
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(0);
    }

    @Test
    void shouldReturnEmptyList_whenNoAnimalsMatchName() {

        restTestClient.get()
            .uri(
                uriBuilder -> uriBuilder
                    .path("/api/v1/animals")
                    .queryParam("name", "NonExistentAnimal")
                    .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.items")
            .isArray()
            .jsonPath("$.items.length()")
            .isEqualTo(0);
    }

    private void createAnimal(String name, SpeciesRequest species, Integer age) {

        var animal = cz.kuzna.farm.demo.core.animal.domain.Animal.builder()
            .externalId(UUID.randomUUID())
            .name(name)
            .species(AnimalSpecies.valueOf(species.getValue()))
            .age(age)
            .build();

        animalJpaRepositoryAdapter.create(animal);
    }
}
