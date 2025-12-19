package cz.kuzna.farm.demo.core.animal.domain;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AnimalFilter {

    AnimalSpecies species;
    String name;
    Integer minAge;
    Integer maxAge;
}
