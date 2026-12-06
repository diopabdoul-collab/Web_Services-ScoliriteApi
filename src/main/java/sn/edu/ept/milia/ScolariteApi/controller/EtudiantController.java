package sn.edu.ept.milia.ScolariteApi.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.edu.ept.milia.ScolariteApi.entities.Etudiant;
import sn.edu.ept.milia.ScolariteApi.services.EtudiantService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;

//    Commentaire : docummentation

    @Operation(
            summary = "Lister tous les étudiants",
            description = "Retourne la liste complète des étudiants enregistrés dans l'établissement"
    )
    @GetMapping
    public List<Etudiant> getAll(){
        return etudiantService.getAllEtudiants();
    }

    @Operation(
            summary = "Rechercher un étudiant par son identifiant",
            description = "Retourne les informations d'un étudiant à partir de son ID, ou null s'il n'existe pas"
    )
    @GetMapping("/{id}")
    public Etudiant getById(@PathVariable Integer id){
        Optional<Etudiant> res=etudiantService.findById(id);
        if(res.isPresent()){
            Etudiant etudiant=res.get();
            return  etudiant;
        }
        return null;
    }

    @Operation(
            summary = "Ajouter un nouvel étudiant",
            description = "Crée et enregistre un nouvel étudiant dans la base de données"
    )
    @PostMapping
    public Etudiant ajouter(@RequestBody Etudiant etudiant){
        return etudiantService.ajouterEtudiant(etudiant);
    }

    @Operation(
            summary = "Modifier un étudiant existant",
            description = "Met à jour les informations d'un étudiant identifié par son ID"
    )
    @PutMapping("/{id}")
    public Etudiant update(
            @PathVariable Integer id,
            @RequestBody Etudiant etudiant){

        return etudiantService.updateEtudiant(id, etudiant);
    }

//    @PostMapping
//    public void createEtudiant(@RequestBody Etudiant e){
//        etudiantService.create(e);
//    }
//
//    @PutMapping
//    public void modifEtudiant(@RequestBody Etudiant e){
//        etudiantService.update(e);
//    }
}