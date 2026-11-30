package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // requête dérivée : SELECT v FROM Vehicule v WHERE v.categorie = ?1
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    // requête dérivée : SELECT v FROM Vehicule v
    //                   WHERE v.categorie = ?1 AND v.tarifJournalier BETWEEN ?2 AND ?3
    List<Vehicule> findByCategorieAndTarifJournalierBetween(CategorieVehicule categorie, BigDecimal min, BigDecimal max);

    // requête dérivée avec jointure sur la relation agence (Agence_Nom = v.agence.nom) :
    // SELECT v FROM Vehicule v JOIN v.agence a
    // WHERE v.categorie = ?1 AND UPPER(a.nom) = UPPER(?2)
    List<Vehicule> findByCategorieAndAgence_NomIgnoreCase(CategorieVehicule categorie, String nomAgence);
}
