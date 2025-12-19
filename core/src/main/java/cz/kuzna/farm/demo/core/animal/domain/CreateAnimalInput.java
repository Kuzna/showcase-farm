package cz.kuzna.farm.demo.core.animal.domain;

import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

@Builder
@Value
public class CreateAnimalInput {

    @NonNull
    String name;
    @NonNull
    AnimalSpecies species;
    @NonNull
    Integer age;
}
