package fr.alltech.eca.config;

import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configure l'initialisation de la base de données MongoDB à l'aide de Liquibase.
 */
@Configuration
public class LiquibaseConfiguration {

    /**
     * Chemin vers le changelog Liquibase à exécuter.
     * Utilise le changelog principal par défaut si aucune valeur n'est configurée.
     */
    @Value("${eca.liquibase.changelog:db/changelog/db.changelog-master.xml}")
    private String changelog;

    /**
     * Logger utilisé pour suivre le déroulement de l'initialisation de la base de données.
     */
    private static final Logger log =
            LoggerFactory.getLogger(LiquibaseConfiguration.class);

    /**
     * Déclare le composant chargé d'exécuter les migrations Liquibase au démarrage
     * de l'application lorsque la propriété eca.liquibase.enabled est définie à true.
     *
     * @param mongoUri URI de connexion à la base de données MongoDB
     * @return le composant chargé d'exécuter les migrations Liquibase
     */
    @Bean
    @ConditionalOnProperty(
            prefix = "eca.liquibase",
            name = "enabled",
            havingValue = "true"
    )
    public ApplicationRunner liquibaseRunner(
            @Value("${spring.mongodb.uri}") String mongoUri) {

        return args -> {

            log.info("Starting Liquibase database initialization...");

            try (Database database = DatabaseFactory.getInstance()
                    .openDatabase(
                            mongoUri,
                            null,
                            null,
                            null,
                            null
                    )) {

                try (Liquibase liquibase = new Liquibase(
                        changelog,
                        new ClassLoaderResourceAccessor(),
                        database
                )) {

                    liquibase.update("");
                }
            }

            log.info("Liquibase database initialization completed.");
        };
    }
}