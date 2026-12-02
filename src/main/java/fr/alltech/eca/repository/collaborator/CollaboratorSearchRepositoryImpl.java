package fr.alltech.eca.repository.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Implémente les fonctionnalités de recherche personnalisées des collaborateurs.
 * Utilise MongoTemplate pour construire et exécuter les requêtes MongoDB.
 */
@Repository
public class CollaboratorSearchRepositoryImpl
        implements CollaboratorSearchRepository {

    private final MongoTemplate mongoTemplate;

    /**
     * Initialise le repository avec le modèle d'accès à MongoDB.
     *
     * @param mongoTemplate outil Spring permettant de construire et d'exécuter les requêtes MongoDB
     */
    public CollaboratorSearchRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Recherche des collaborateurs à partir d'une requête composée d'un ou plusieurs termes.
     * Chaque terme doit correspondre au prénom, au nom, au code d'agence ou à la valeur
     * d'un tag de type sollicitable, profession, client ou mission.
     * Les termes sont combinés avec une condition ET, tandis que les champs recherchés
     * pour chaque terme sont combinés avec une condition OU.
     *
     * @param query texte saisi pour effectuer la recherche ; une valeur vide ou nulle ne filtre pas les résultats
     * @return liste des collaborateurs correspondants, triée par nom puis par prénom
     */
    @Override
    public List<Collaborator> search(String query) {
        Query mongoQuery = new Query();

        if (query != null && !query.isBlank()) {
            // Sépare la requête en termes individuels en utilisant les espaces comme séparateurs.
            String[] searchTerms = query.trim().split("\\s+");

            List<Criteria> termCriteria = new ArrayList<>();

            for (String term : searchTerms) {
                // Échappe les caractères spéciaux pour rechercher le terme littéralement dans MongoDB.
                String searchTerm = Pattern.quote(term);

                // Recherche le terme dans le prénom ou le nom du collaborateur.
                Criteria nameCriteria = new Criteria().orOperator(
                        Criteria.where("firstName").regex(searchTerm, "i"),
                        Criteria.where("lastName").regex(searchTerm, "i")
                );

                // Recherche le terme dans la valeur des tags appartenant aux catégories autorisées.
                Criteria tagCriteria = Criteria.where("tags")
                        .elemMatch(
                                Criteria.where("type")
                                        .in("solicitable", "profession", "client", "mission")
                                        .and("value").regex(searchTerm, "i")
                        );

                // Un terme peut correspondre à un nom, à un code d'agence ou à un tag.
                Criteria termMatch = new Criteria().orOperator(
                        nameCriteria,
                        Criteria.where("agencyCode").regex(searchTerm, "i"),
                        tagCriteria
                );

                termCriteria.add(termMatch);
            }

            // Tous les termes saisis doivent être retrouvés dans au moins un des champs recherchés.
            mongoQuery.addCriteria(
                    new Criteria().andOperator(
                            termCriteria.toArray(new Criteria[0])
                    )
            );
        }

        // Trie les résultats par nom, puis par prénom, dans l'ordre alphabétique.
        mongoQuery.with(Sort.by(
                Sort.Order.asc("lastName"),
                Sort.Order.asc("firstName")
        ));

        return mongoTemplate.find(mongoQuery, Collaborator.class);
    }
}