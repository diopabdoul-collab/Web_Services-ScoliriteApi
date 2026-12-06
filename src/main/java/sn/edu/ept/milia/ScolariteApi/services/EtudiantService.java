package sn.edu.ept.milia.ScolariteApi.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sn.edu.ept.milia.ScolariteApi.entities.Etudiant;
import sn.edu.ept.milia.ScolariteApi.repositories.EtudiantRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    public List<Etudiant> getAllEtudiants(){
        return etudiantRepository.findAll();
    }

    public Optional<Etudiant> findById(Integer id){
        return etudiantRepository.findById(id);
    }

    public Etudiant ajouterEtudiant(Etudiant etudiant){
        return etudiantRepository.save(etudiant);
    }

    public Etudiant updateEtudiant(Integer id, Etudiant etudiant){

        Optional<Etudiant> res = etudiantRepository.findById(id);

        if(res.isPresent()){

            Etudiant etudiantAModifier = res.get();

            etudiantAModifier.setNom(etudiant.getNom());
            etudiantAModifier.setPrenom(etudiant.getPrenom());
            etudiantAModifier.setAdresse(etudiant.getAdresse());
            etudiantAModifier.setTelephone(etudiant.getTelephone());
            etudiantAModifier.setGenre(etudiant.getGenre());
            etudiantAModifier.setDateNaissance(etudiant.getDateNaissance());
            etudiantAModifier.setIsSenegalais(etudiant.getIsSenegalais());
            etudiantAModifier.setEmail(etudiant.getEmail());
            etudiantAModifier.setMotDePasse(etudiant.getMotDePasse());
            etudiantAModifier.setDateModification(LocalDateTime.now());

            return etudiantRepository.save(etudiantAModifier);
        }

        return null;
    }

//    public void create(Etudiant e) {
//        etudiantRepository.save(e);
//    }
//
//    public void update(Etudiant e) {
//        etudiantRepository.save(e);
//    }
}