package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.entites.Client;

public interface IClientRepository extends JpaRepository<Client, Long> {
}
