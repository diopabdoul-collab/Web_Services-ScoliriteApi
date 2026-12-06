package sn.edu.ept.milia.ScolariteApi.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// S'exécute en tout premier au lancement grâce à Integer.MIN_VALUE (quel que soit le profil actif)
@Order(Integer.MIN_VALUE)
@Component
public class Demarrage implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        // Messages affichés lors du démarrage initial de l'application
        System.out.println("Démarrage du serveur");
        System.out.println("Valeur_Minim : "+Integer.MIN_VALUE);
    }
}
