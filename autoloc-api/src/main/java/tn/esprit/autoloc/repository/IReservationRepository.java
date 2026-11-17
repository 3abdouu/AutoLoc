package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;

@Repository
public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Vrai si une autre réservation (non annulée) du même véhicule chevauche la période [debut, fin].
     * Remplace la boucle findAll() de LocationManager (Atelier 6).
     */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.vehicule.idVehicule = :idVehicule
              and r.idReservation <> :idReservation
              and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
              and r.dateDebut <= :fin and r.dateFin >= :debut""")
    boolean existeChevauchement(@Param("idVehicule") Long idVehicule,
                                @Param("idReservation") Long idReservation,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin);
}
