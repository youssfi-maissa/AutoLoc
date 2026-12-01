package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.entites.Reservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
}
