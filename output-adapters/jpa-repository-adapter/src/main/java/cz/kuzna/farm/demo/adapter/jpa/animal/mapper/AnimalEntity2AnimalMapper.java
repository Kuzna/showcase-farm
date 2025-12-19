package cz.kuzna.farm.demo.adapter.jpa.animal.mapper;

import cz.kuzna.farm.demo.adapter.jpa.animal.entity.AnimalEntity;
import cz.kuzna.farm.demo.core.animal.domain.Animal;
import org.mapstruct.Mapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper
public interface AnimalEntity2AnimalMapper {

    Animal map(AnimalEntity animal);

    default OffsetDateTime mapOffsetDateTime(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }

        return OffsetDateTime.of(localDateTime, OffsetDateTime.now().getOffset()).withOffsetSameInstant(ZoneOffset.UTC);
    }
}
