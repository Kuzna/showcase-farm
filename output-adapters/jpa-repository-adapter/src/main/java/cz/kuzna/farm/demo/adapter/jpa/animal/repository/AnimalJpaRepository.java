package cz.kuzna.farm.demo.adapter.jpa.animal.repository;

import cz.kuzna.farm.demo.adapter.jpa.animal.entity.AnimalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface AnimalJpaRepository extends JpaRepository<AnimalEntity, Long>, JpaSpecificationExecutor<AnimalEntity> {

    boolean existsByName(String name);

    Optional<AnimalEntity> findByExternalId(UUID externalId);
}
