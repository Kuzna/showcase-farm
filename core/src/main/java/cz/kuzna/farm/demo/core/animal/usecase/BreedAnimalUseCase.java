package cz.kuzna.farm.demo.core.animal.usecase;

import cz.kuzna.farm.demo.core.animal.adapter.AnimalRepositoryAdapter;
import cz.kuzna.farm.demo.core.animal.domain.Animal;
import cz.kuzna.farm.demo.core.animal.domain.BreedAnimalInput;
import cz.kuzna.farm.demo.core.error.domain.ErrorCode;
import cz.kuzna.farm.demo.core.error.exception.NotFoundException;
import cz.kuzna.farm.demo.core.error.exception.ValidationException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BreedAnimalUseCase {

    private static final int MIN_BREEDING_AGE = 2;

    private final AnimalRepositoryAdapter animalRepositoryAdapter;

    @NonNull
    public Animal execute(@NonNull BreedAnimalInput breedAnimalInput) {

        validateBreedingInput(breedAnimalInput);

        return breedAnimal(breedAnimalInput);
    }

    private void validateBreedingInput(BreedAnimalInput breedAnimalInput) {

        if (breedAnimalInput.getFirstPartnerExternalId().equals(breedAnimalInput.getSecondPartnerExternalId())) {
            throw new ValidationException("Same animal used as partner", ErrorCode.SAME_PARTNER);
        }
    }

    private Animal breedAnimal(BreedAnimalInput breedAnimalInput) {

        var firstPartner = getAnimalByExternalId(breedAnimalInput.getFirstPartnerExternalId());
        var secondPartner = getAnimalByExternalId(breedAnimalInput.getSecondPartnerExternalId());

        validateBreeding(firstPartner, secondPartner);

        var offspringName = generateOffspringName(firstPartner.getName(), secondPartner.getName());

        var offspring = Animal.builder()
            .externalId(UUID.randomUUID())
            .name(offspringName)
            .species(firstPartner.getSpecies())
            .age(0)
            .build();

        return animalRepositoryAdapter.create(offspring);
    }

    private String generateOffspringName(String firstName, String secondName) {

        return firstName + "-" + secondName;
    }

    private Animal getAnimalByExternalId(UUID externalId) {

        return animalRepositoryAdapter.getByExternalId(externalId)
            .orElseThrow(() -> new NotFoundException("Animal not found with id: " + externalId));
    }

    private void validateBreeding(Animal firstPartner, Animal secondPartner) {

        if (firstPartner.getSpecies() != secondPartner.getSpecies()) {
            throw new ValidationException("Animals must be of the same species to breed", ErrorCode.SPECIES_MISMATCH);
        }

        if (firstPartner.getAge() < MIN_BREEDING_AGE || secondPartner.getAge() < MIN_BREEDING_AGE) {
            throw new ValidationException(
                "One or both parents are below the minimum age limit of " + MIN_BREEDING_AGE + " years",
                ErrorCode.MIN_AGE_NOT_MET);
        }
    }
}
