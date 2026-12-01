package fr.alltech.eca.repository.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.regex.Pattern;

@Repository
public class CollaboratorSearchRepositoryImpl
        implements CollaboratorSearchRepository {

    private final MongoTemplate mongoTemplate;

    public CollaboratorSearchRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Collaborator> search(String query) {

        Query mongoQuery = new Query();

        if (query != null && !query.isBlank()) {

            String searchTerm = Pattern.quote(query.trim());

            Criteria nameCriteria = new Criteria().orOperator(
                    Criteria.where("firstName")
                            .regex(searchTerm, "i"),
                    Criteria.where("lastName")
                            .regex(searchTerm, "i")
            );

            Criteria tagCriteria = Criteria.where("tags")
                    .elemMatch(
                            Criteria.where("type").is("SOLICITABLE")
                                    .and("value").regex(searchTerm, "i")
                    );

            mongoQuery.addCriteria(
                    new Criteria().orOperator(
                            nameCriteria,
                            Criteria.where("agencyCode")
                                    .regex(searchTerm, "i"),
                            Criteria.where("presentation")
                                    .regex(searchTerm, "i"),
                            tagCriteria
                    )
            );
        }

        mongoQuery.with(
                Sort.by(
                        Sort.Order.asc("lastName"),
                        Sort.Order.asc("firstName")
                )
        );

        return mongoTemplate.find(mongoQuery, Collaborator.class);
    }
}