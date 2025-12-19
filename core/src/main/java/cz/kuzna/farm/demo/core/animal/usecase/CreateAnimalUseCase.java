package cz.kuzna.farm.demo.core.animal.usecase;

import cz.kuzna.farm.demo.core.animal.adapter.AnimalRepositoryAdapter;
import cz.kuzna.farm.demo.core.animal.domain.Animal;
import cz.kuzna.farm.demo.core.animal.domain.CreateAnimalInput;
import cz.kuzna.farm.demo.core.error.domain.ErrorCode;
import cz.kuzna.farm.demo.core.error.exception.ValidationException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CreateAnimalUseCase {

    private final AnimalRepositoryAdapter animalRepositoryAdapter;

    public Animal execute(@NonNull CreateAnimalInput input) {

        validate(input);
        return createAnimal(input);
    }

    private void validate(@NonNull CreateAnimalInput input) {

        if (input.getName().trim().isEmpty()) {
            throw new ValidationException("Animal name cannot be empty", ErrorCode.FIELD_INVALID);
        }

        var existsWithSameName = animalRepositoryAdapter.existsByName(input.getName());

        if (existsWithSameName) {
            throw new ValidationException("Animal name already exists", ErrorCode.ALREADY_EXISTS);
        }

        if (input.getAge() < 2) {
            throw new ValidationException("Animal must be at least 2 years old.", ErrorCode.MIN_AGE_NOT_MET);
        }
    }

    private Animal createAnimal(@NonNull CreateAnimalInput input) {

        validate(input);

        var newAnimalToCreate = createAnimalObject(input);

        return animalRepositoryAdapter.create(newAnimalToCreate);
    }

    private Animal createAnimalObject(@NonNull CreateAnimalInput input) {

        return Animal.builder()
            .externalId(UUID.randomUUID())
            .name(input.getName())
            .age(input.getAge())
            .species(input.getSpecies())
            .build();
    }
}
