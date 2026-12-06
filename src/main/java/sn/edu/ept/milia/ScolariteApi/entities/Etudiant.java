package sn.edu.ept.milia.ScolariteApi.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Etudiant {
    @Schema (
            description = "L'identifiant de l'étudiant doit être unique.",
            example = "5"
    )
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Schema(
            description = "Le nom de famille de l'étudiant (obligatoire)",
            example = "Diop"
    )
    private String nom;

    @Schema(
            description = "Le prénom de l'étudiant (obligatoire)",
            example = "Abdoulaye"
    )
    private String prenom;

    private String adresse;

    @Schema(
            description = "Numéro de téléphone de l'étudiant ou de l'un de ses parents",
            example = "+221 XX XXX XX XX"
    )
    private String telephone;

    @Enumerated(EnumType.STRING)
    private Genre genre;

    @Schema(
            description = "Date de naissance de l'étudiant (âge compris entre 22 et 35 ans à la génération)",
            example = "2001-05-15"
    )
    private LocalDate dateNaissance;

    private LocalDateTime dateModification;

    @Schema(
            description = "Indique si l'étudiant est de nationalité sénégalaise",
            example = "true"
    )
    private Boolean isSenegalais;

    @Schema(
            description = "Adresse email académique ou personnelle de l'étudiant",
            example = "abdoulaye.diop@ept.edu.sn"
    )
    private String email;

    @Schema(
            description = "Mot de passe de l'étudiant (5 caractères générés par défaut)",
            example = "aB9kP"
    )
    private String motDePasse;

    @Override
    public String toString() {
        return "Etudiant{id=" + id
                + ", prenom='" + prenom + '\''
                + ", nom='" + nom + '\''
                + ", genre=" + genre
                + ", senegalais=" + isSenegalais
                + ", dateNaissance=" + dateNaissance
                + ", email='" + email + '\''
                + '}';
    }

}