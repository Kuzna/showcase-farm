package cz.kuzna.farm.demo.core.animal.domain;

import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
@Value
public class Animal {

    Long id;
    @NonNull
    UUID externalId;
    @NonNull
    String name;
    @NonNull
    AnimalSpecies species;
    @NonNull
    Integer age;
    OffsetDateTime createdAt;
}
