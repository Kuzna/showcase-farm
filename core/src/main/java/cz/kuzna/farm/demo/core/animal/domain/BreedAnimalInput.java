package cz.kuzna.farm.demo.core.animal.domain;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class BreedAnimalInput {

    UUID firstPartnerExternalId;
    UUID secondPartnerExternalId;
}
