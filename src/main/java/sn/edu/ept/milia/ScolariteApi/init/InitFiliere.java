package sn.edu.ept.milia.ScolariteApi.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(2)
@Profile({"dev", "test"})
@Component
public class InitFiliere implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        // Message d'initialisation des filières (exécuté en 2ème position sur les profils dev et test)
        System.out.println("Init Filière");
    }
}
