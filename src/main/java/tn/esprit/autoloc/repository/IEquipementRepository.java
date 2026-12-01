package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.entites.Equipement;

public interface IEquipementRepository extends JpaRepository<Equipement, Long> {
}
