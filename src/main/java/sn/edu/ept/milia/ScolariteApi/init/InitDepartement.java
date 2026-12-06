package sn.edu.ept.milia.ScolariteApi.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// @Order(4) // Ancien ordre remplacé pour exécuter l'initialisation des départements en premier (comme le prof)
@Order(1)
@Profile({"dev", "test"})
@Component
public class InitDepartement implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        // Message d'initialisation des départements au démarrage (profils dev et test)
        System.out.println("Init Département");
    }
}
