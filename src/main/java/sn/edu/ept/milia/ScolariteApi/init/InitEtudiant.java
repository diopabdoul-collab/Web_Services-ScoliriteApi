package sn.edu.ept.milia.ScolariteApi.init;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import sn.edu.ept.milia.ScolariteApi.entities.Etudiant;
import sn.edu.ept.milia.ScolariteApi.entities.Genre;
import sn.edu.ept.milia.ScolariteApi.repositories.EtudiantRepository;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
// @Order(5) // Ancien ordre remplacé par 4 comme dans le projet du professeur (après Département=1, Filière=2, Classe=3)
@Order(4)
@Profile({"dev", "test"})
@RequiredArgsConstructor
@Component
public class InitEtudiant implements CommandLineRunner {

    // Nombre d'étudiants injecté depuis la configuration / variable d'environnement NB_ETUDIANTS
    @Value("${tests.nbEtudiants}")
    private Integer nbEtudiantsToCreate;
//    @Value("${scolarite.responsable.email}")
//    private String email;

//    private Double tauxHomme = 0.45;
//    private Double tauxFemme = 0.55;
//    private Double tauxSN = 0.97;

    // Taux d'hommes injecté depuis la variable d'environnement TAUX_HOMME (ou tauxHomme)
    @Value("${tests.tauxHomme}")
    private Double tauxHomme;

    // Taux d'étudiants sénégalais injecté depuis la variable d'environnement TAUX_SENEGALAIS (ou tauxSenegalais)
    @Value("${tests.tauxSenegalais}")
    private Double tauxSenegalais;

    private final EtudiantRepository etudiantRepository;

    private final Random random = new Random();
    private final Set<String> emailsGeneres = new HashSet<>();

    @Override
    public void run(String... args) throws Exception {
        log.debug("Début initialisation des étudiants");

//        System.out.println("Email_Scolarité="+email);

        long nbEtudiants=etudiantRepository.count();
        log.info("Nombre d'etudiants dans la base : {} ", nbEtudiants);
//        System.out.println("\nNombre d'étudiant dans la base = \n"+nbEtudiants);

//        if(nbEtudiants==0) {
//            System.out.println("Initialisation des etudiants");
//            Etudiant e1 = new Etudiant();
//            e1.setPrenom("Abdou");
//            e1.setNom("Ba");
//            e1.setAdresse("Thies");
//            e1.setGenre(Genre.MASCULIN);
//            e1.setDateNaissance(LocalDate.of(2000, 12, 21));
//            e1.setDateModification(LocalDateTime.now());
//            etudiantRepository.save(e1);
//
//            // Deuxième étudiant
//            Etudiant e2 = new Etudiant();
//            e2.setPrenom("Fatou");
//            e2.setNom("Diop");
//            e2.setAdresse("Dakar");
//            e2.setGenre(Genre.FEMININ);
//            e2.setDateNaissance(LocalDate.of(2001, 5, 15));
//            e2.setDateModification(LocalDateTime.now());
//
//            etudiantRepository.save(e2);
//
//            // Troisième étudiant
//            Etudiant e3 = new Etudiant();
//            e3.setPrenom("Mamadou");
//            e3.setNom("Fall");
//            e3.setAdresse("Saint-Louis");
//            e3.setGenre(Genre.MASCULIN);
//            e3.setDateNaissance(LocalDate.of(2002, 8, 10));
//            e3.setDateModification(LocalDateTime.now());
//
//            etudiantRepository.save(e3);
//
//            System.out.println("Enregistrement des étudiants terminé");
//
//            long nbEtudiantsEng=etudiantRepository.count();
//            System.out.print("\nNombre d'étudiant dans la base = \n\n"+nbEtudiantsEng);
//        }

        if(nbEtudiants==0) {
            log.warn("Pas d'étudiant dans la base de données");
            log.warn("Début creation automatique de {} étudiants (tauxHomme={}, tauxSenegalais={})",
                    nbEtudiantsToCreate, tauxHomme, tauxSenegalais);
            for(int i=0;i<nbEtudiantsToCreate;i++) {
                Etudiant e = generateEtudiant();
                etudiantRepository.save(e);
                log.info("Étudiant généré et enregistré : {}", e);
            }
        }else{
            log.warn("Il existe deja des etudiant dans la base, pas d'initialisation");
        }
    }

    private Etudiant generateEtudiant() {
//        log.debug("Creation aléatoire d'etudiant dans la base");
//        Etudiant e = generateEtudiant();
//        Random random = new Random();
//        if(Math.random()<tauxSN){
//            log.debug("Un etudiant sénégalais sera créé");
//            int posNom = random.nextInt(DataGenUtils.NOMS_FAMILLE.length);
//            String nom = DataGenUtils.NOMS_FAMILLE[posNom];
//            if (Math.random()<tauxHomme){
//                log.debug("Un etudiant (homme) est créé");
//            }else {
//                log.debug("Une etudiante (femme) est créée");
//            }
//        }else {
//            log.debug("Un etudiant étranger sera créé");
//            if (Math.random()<tauxHomme){
//                log.debug("Un etudiant étranger (homme) est créé");
//            }else {
//                log.debug("Une etudiante étrangere (femme) est créée");
//            }
//        }
//        return null;

        log.debug("Création aléatoire d'un nouvel étudiant");
        Etudiant e = new Etudiant();
        String[] nomsTab;
        String[] prenomsTab;
        String[] villesTab;
        Genre genre;

        if (Math.random() < tauxSenegalais) {
            log.debug("Profil sélectionné : étudiant sénégalais");
            e.setIsSenegalais(true);
            nomsTab = DataGenUtils.NOMS_SN;
            villesTab = DataGenUtils.VILLES_SN;
            if (Math.random() < tauxHomme) {
                log.debug("Genre sélectionné : masculin (Sénégal)");
                prenomsTab = DataGenUtils.PRENOMS_H_SN;
                genre = Genre.MASCULIN;
            } else {
                log.debug("Genre sélectionné : féminin (Sénégal)");
                prenomsTab = DataGenUtils.PRENOMS_F_SN;
                genre = Genre.FEMININ;
            }
            e.setTelephone(generateTelephoneSenegal());
        } else {
            log.debug("Profil sélectionné : étudiant étranger (Afrique)");
            e.setIsSenegalais(false);
            nomsTab = DataGenUtils.NOMS_AFR;
            villesTab = DataGenUtils.VILLES_AFR;
            if (Math.random() < tauxHomme) {
                log.debug("Genre sélectionné : masculin (étranger)");
                prenomsTab = DataGenUtils.PRENOMS_H_AFR;
                genre = Genre.MASCULIN;
            } else {
                log.debug("Genre sélectionné : féminin (étranger)");
                prenomsTab = DataGenUtils.PRENOMS_F_AFR;
                genre = Genre.FEMININ;
            }
            e.setTelephone(generateTelephoneAfrique());
        }

        String prenom = randomValue(prenomsTab);
        String nom = randomValue(nomsTab);

        e.setPrenom(prenom);
        e.setNom(nom);
        e.setGenre(genre);
        e.setAdresse(randomValue(villesTab));

        // Consignes du tableau :
        // 1. Date de naissance correspondant à un âge compris entre 22 et 35 ans
        e.setDateNaissance(generateDateNaissance(22, 35));

        // 2. Génération de l'adresse email à partir du prénom et du nom
        e.setEmail(generateEmail(prenom, nom));

        // 3. Génération d'un mot de passe aléatoire de 5 caractères
        e.setMotDePasse(generateMotDePasse(5));

        e.setDateModification(LocalDateTime.now());
        return e;
    }

    private String randomValue(String[] tab){
        int pos = random.nextInt(tab.length);
        return tab[pos].trim();
    }

    /**
     * Génère une date de naissance aléatoire pour un âge compris entre ageMin et ageMax ans (inclus).
     */
    private LocalDate generateDateNaissance(int ageMin, int ageMax) {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dateMin = aujourdhui.minusYears(ageMax);
        LocalDate dateMax = aujourdhui.minusYears(ageMin);
        long jourAleatoire = ThreadLocalRandom.current()
                .nextLong(dateMin.toEpochDay(), dateMax.toEpochDay() + 1);
        return LocalDate.ofEpochDay(jourAleatoire);
    }

    /**
     * Génère une adresse email normalisée (sans accents ni espaces) et unique : prenom.nom@ept.edu.sn
     */
    private String generateEmail(String prenom, String nom) {
        String prenomNettoye = normaliserPourEmail(prenom);
        String nomNettoye = normaliserPourEmail(nom);
        String base = prenomNettoye + "." + nomNettoye;
        String domaine = "@ept.edu.sn";

        String candidat = base + domaine;
        int compteur = 2;
        while (!emailsGeneres.add(candidat)) {
            candidat = base + compteur + domaine;
            compteur++;
        }
        return candidat;
    }

    private String normaliserPourEmail(String texte) {
        String sansAccents = Normalizer.normalize(texte.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sansAccents
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", ".")
                .replaceAll("^\\.|\\.$", "");
    }

    /**
     * Génère un mot de passe aléatoire de la longueur demandée (5 caractères).
     */
    private String generateMotDePasse(int longueur) {
        StringBuilder sb = new StringBuilder(longueur);
        for (int i = 0; i < longueur; i++) {
            int index = random.nextInt(DataGenUtils.CARACTERES_MDP.length());
            sb.append(DataGenUtils.CARACTERES_MDP.charAt(index));
        }
        return sb.toString();
    }

    private String generateTelephoneSenegal() {
        String prefixe = randomValue(DataGenUtils.PREFIXES_TEL_SN);
        int bloc1 = 100 + random.nextInt(900);
        int bloc2 = 10 + random.nextInt(90);
        int bloc3 = 10 + random.nextInt(90);
        return String.format("+221 %s %03d %02d %02d", prefixe, bloc1, bloc2, bloc3);
    }

    private String generateTelephoneAfrique() {
        String indicatif = randomValue(DataGenUtils.INDICATIFS_AFR);
        int bloc1 = 10 + random.nextInt(90);
        int bloc2 = 100 + random.nextInt(900);
        int bloc3 = 100 + random.nextInt(900);
        return String.format("%s %02d %03d %03d", indicatif, bloc1, bloc2, bloc3);
    }
}