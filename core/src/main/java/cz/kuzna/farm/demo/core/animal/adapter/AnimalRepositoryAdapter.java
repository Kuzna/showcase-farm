package cz.kuzna.farm.demo.core.animal.adapter;

import cz.kuzna.farm.demo.core.animal.domain.Animal;
import cz.kuzna.farm.demo.core.animal.domain.AnimalFilter;
import lombok.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnimalRepositoryAdapter {

    Animal create(Animal animal);

    boolean existsByName(String name);

    Optional<Animal> getByExternalId(@NonNull UUID externalId);

    List<Animal> findByFilter(AnimalFilter filter);
}
