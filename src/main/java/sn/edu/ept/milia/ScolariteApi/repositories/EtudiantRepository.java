package sn.edu.ept.milia.ScolariteApi.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.milia.ScolariteApi.entities.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Integer> {
}
