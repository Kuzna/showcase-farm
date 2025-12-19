package cz.kuzna.farm.demo.adapter.jpa.animal.adapter;

import cz.kuzna.farm.demo.adapter.jpa.animal.mapper.Animal2AnimalEntityMapper;
import cz.kuzna.farm.demo.adapter.jpa.animal.mapper.AnimalEntity2AnimalMapper;
import cz.kuzna.farm.demo.adapter.jpa.animal.repository.AnimalJpaRepository;
import cz.kuzna.farm.demo.adapter.jpa.animal.specification.AnimalSpecificationFactory;
import cz.kuzna.farm.demo.core.animal.adapter.AnimalRepositoryAdapter;
import cz.kuzna.farm.demo.core.animal.domain.Animal;
import cz.kuzna.farm.demo.core.animal.domain.AnimalFilter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(readOnly = true)
@RequiredArgsConstructor
@Component
public class AnimalJpaRepositoryAdapter implements AnimalRepositoryAdapter {

    private final AnimalJpaRepository animalJpaRepository;
    private final Animal2AnimalEntityMapper animal2AnimalEntityMapper;
    private final AnimalEntity2AnimalMapper animalEntity2AnimalMapper;
    private final AnimalSpecificationFactory animalSpecificationFactory;

    @Transactional
    @Override
    public Animal create(@NonNull Animal animal) {

        var animalEntity = animal2AnimalEntityMapper.map(animal);

        var savedAnimalEntity = animalJpaRepository.save(animalEntity);

        return animalEntity2AnimalMapper.map(savedAnimalEntity);
    }

    @Override
    public boolean existsByName(@NonNull String name) {

        return animalJpaRepository.existsByName(name);
    }

    @Override
    public Optional<Animal> getByExternalId(@NonNull UUID externalId) {

        return animalJpaRepository.findByExternalId(externalId)
            .map(animalEntity2AnimalMapper::map);
    }

    @Override
    public List<Animal> findByFilter(AnimalFilter filter) {

        var spec = animalSpecificationFactory.create(filter);

        return animalJpaRepository.findAll(spec)
            .stream()
            .map(animalEntity2AnimalMapper::map)
            .toList();
    }

}
