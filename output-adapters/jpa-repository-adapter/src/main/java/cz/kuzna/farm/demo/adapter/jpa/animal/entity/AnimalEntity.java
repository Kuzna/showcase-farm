package cz.kuzna.farm.demo.adapter.jpa.animal.entity;

import cz.kuzna.farm.demo.adapter.jpa.audit.AbstractAuditedEntity;
import cz.kuzna.farm.demo.core.animal.domain.AnimalSpecies;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "animal")
@SequenceGenerator(name = "animal_seq_gen", sequenceName = "animal_id_seq", allocationSize = 1)
public class AnimalEntity extends AbstractAuditedEntity {

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "animal_seq_gen")
    @Id
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true)
    private UUID externalId;

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalSpecies species;

    @Column(nullable = false)
    private Integer age;
}
