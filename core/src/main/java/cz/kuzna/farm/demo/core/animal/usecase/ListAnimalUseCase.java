package cz.kuzna.farm.demo.core.animal.usecase;

import cz.kuzna.farm.demo.core.animal.adapter.AnimalRepositoryAdapter;
import cz.kuzna.farm.demo.core.animal.domain.Animal;
import cz.kuzna.farm.demo.core.animal.domain.AnimalFilter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ListAnimalUseCase {

    private final AnimalRepositoryAdapter animalRepositoryAdapter;

    public List<Animal> execute(@NonNull AnimalFilter animalFilter) {

        return animalRepositoryAdapter.findByFilter(animalFilter);
    }
}
