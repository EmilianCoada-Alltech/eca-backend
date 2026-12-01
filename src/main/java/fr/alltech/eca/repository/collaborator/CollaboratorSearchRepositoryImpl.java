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
            String[] searchTerms = query.trim().split("\\s+");

            List<Criteria> termCriteria = new ArrayList<>();

            for (String term : searchTerms) {
                String searchTerm = Pattern.quote(term);

                Criteria nameCriteria = new Criteria().orOperator(
                        Criteria.where("firstName").regex(searchTerm, "i"),
                        Criteria.where("lastName").regex(searchTerm, "i")
                );

                Criteria tagCriteria = Criteria.where("tags")
                        .elemMatch(
                                Criteria.where("type")
                                        .in("SOLICITABLE", "profession", "client", "mission")
                                        .and("value").regex(searchTerm, "i")
                        );

                Criteria termMatch = new Criteria().orOperator(
                        nameCriteria,
                        Criteria.where("agencyCode").regex(searchTerm, "i"),
                        Criteria.where("presentation").regex(searchTerm, "i"),
                        tagCriteria
                );

                termCriteria.add(termMatch);
            }

            mongoQuery.addCriteria(
                    new Criteria().andOperator(
                            termCriteria.toArray(new Criteria[0])
                    )
            );
        }

        mongoQuery.with(Sort.by(
                Sort.Order.asc("lastName"),
                Sort.Order.asc("firstName")
        ));

        return mongoTemplate.find(mongoQuery, Collaborator.class);
    }
}