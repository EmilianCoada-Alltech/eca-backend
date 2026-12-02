package fr.alltech.eca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test d'intégration de l'application ECA Backend.
 * Vérifie que le contexte Spring Boot se charge correctement
 * et que les composants de l'application peuvent être initialisés.
 */
@SpringBootTest
class EcaBackendApplicationTests {

    /**
     * Vérifie que le contexte de l'application se charge sans erreur.
     * <p>
     * Aucun composant n'est testé individuellement ici :
     * le démarrage réussi du contexte Spring Boot suffit à valider ce test.
     */
    @Test
    void contextLoads() {
        // Aucun traitement supplémentaire : le succès du test
        // confirme que le contexte Spring Boot a été initialisé.
    }
}