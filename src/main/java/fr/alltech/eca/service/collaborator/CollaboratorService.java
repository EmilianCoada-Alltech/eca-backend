package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.TagUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.tool.PersonalToolUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.ToolPreferenceUpdateRequest;
import fr.alltech.eca.dto.tool.PersonalToolCreateRequest;
import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.mapper.collaborator.CollaboratorMapper;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.Tag;
import fr.alltech.eca.model.collaborator.ToolPreference;
import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Gère les opérations métier liées aux collaborateurs.
 * Centralise la récupération et la modification des profils, la gestion des tags,
 * ainsi que la gestion des outils officiels et personnels.
 */
@Service
public class CollaboratorService {

    private final CollaboratorRepository collaboratorRepository;
    private final ToolRepository toolRepository;
    private final CollaboratorMapper collaboratorMapper;

    /**
     * Initialise le service avec les repositories et le mapper nécessaires.
     *
     * @param collaboratorRepository accès aux données des collaborateurs
     * @param toolRepository         accès au catalogue des outils officiels
     * @param collaboratorMapper     conversion des modèles en objets de réponse
     */
    public CollaboratorService(
            CollaboratorRepository collaboratorRepository,
            ToolRepository toolRepository,
            CollaboratorMapper collaboratorMapper
    ) {
        this.collaboratorRepository = collaboratorRepository;
        this.toolRepository = toolRepository;
        this.collaboratorMapper = collaboratorMapper;
    }

    /**
     * Récupère un collaborateur à partir de son identifiant Active Directory.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @return collaborateur correspondant
     * @throws CollaboratorNotFoundException si aucun collaborateur ne correspond à cet identifiant
     */
    public Collaborator getCollaboratorById(String adIdentifier) {
        return collaboratorRepository.findById(adIdentifier)
                .orElseThrow(() -> new CollaboratorNotFoundException(adIdentifier));
    }

    /**
     * Récupère le profil personnel d'un collaborateur, comprenant ses outils officiels
     * et ses outils personnels, qu'ils soient visibles ou non sur son profil public.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @return profil personnel avec la liste fusionnée des outils
     */
    public CollaboratorPersonalProfileResponse getCollaboratorPersonalProfile(String adIdentifier) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        // Récupère le catalogue complet des outils officiels.
        List<Tool> officialTools = toolRepository.findAll();

        // Indexe les préférences par identifiant d'outil pour faciliter leur association.
        Map<String, ToolPreference> preferencesByToolId =
                collaborator.getToolPreferences().stream()
                        .collect(Collectors.toMap(
                                ToolPreference::getToolId,
                                Function.identity()
                        ));

        // Chaque outil officiel est conservé dans le profil, même sans préférence enregistrée.
        List<CollaboratorToolResponse> tools = officialTools.stream()
                .map(tool -> {
                    ToolPreference preference = preferencesByToolId.get(tool.getId());

                    // En l'absence de préférence, l'outil est visible par défaut et sa position vaut 0.
                    boolean visible = preference == null || preference.isVisible();
                    int position = preference == null ? 0 : preference.getPosition();

                    return new CollaboratorToolResponse(
                            "OFFICIAL",
                            tool.getId(),
                            tool.getName(),
                            tool.getDescription(),
                            tool.getUrl(),
                            visible,
                            position
                    );
                })
                .toList();

        // Convertit les outils personnels en utilisant leur propre configuration d'affichage.
        List<CollaboratorToolResponse> personalTools =
                collaborator.getPersonalTools().stream()
                        .map(tool -> new CollaboratorToolResponse(
                                "PERSONAL",
                                tool.getId(),
                                tool.getName(),
                                tool.getDescription(),
                                tool.getUrl(),
                                tool.isVisible(),
                                tool.getPosition()
                        ))
                        .toList();

        // Fusionne les deux catégories d'outils et les trie selon la position définie par le collaborateur.
        List<CollaboratorToolResponse> mergedTools =
                java.util.stream.Stream.concat(tools.stream(), personalTools.stream())
                        .sorted(Comparator.comparingInt(CollaboratorToolResponse::position))
                        .toList();

        return collaboratorMapper.toPersonalProfileResponse(collaborator, mergedTools);
    }

    /**
     * Récupère le profil public d'un collaborateur.
     * Seuls les outils configurés comme visibles sont inclus dans la réponse.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @return profil public avec les outils visibles
     */
    public CollaboratorPublicProfileResponse getCollaboratorPublicProfile(String adIdentifier) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        // Récupère le catalogue complet des outils officiels.
        List<Tool> officialTools = toolRepository.findAll();

        // Indexe les préférences par identifiant d'outil pour faciliter leur association.
        Map<String, ToolPreference> preferencesByToolId =
                collaborator.getToolPreferences().stream()
                        .collect(Collectors.toMap(
                                ToolPreference::getToolId,
                                Function.identity()
                        ));

        // Applique les préférences d'affichage aux outils officiels.
        List<CollaboratorToolResponse> officialToolResponses = officialTools.stream()
                .map(tool -> {
                    ToolPreference preference = preferencesByToolId.get(tool.getId());

                    // En l'absence de préférence, l'outil est visible par défaut et sa position vaut 0.
                    boolean visible = preference == null || preference.isVisible();
                    int position = preference == null ? 0 : preference.getPosition();

                    return new CollaboratorToolResponse(
                            "OFFICIAL",
                            tool.getId(),
                            tool.getName(),
                            tool.getDescription(),
                            tool.getUrl(),
                            visible,
                            position
                    );
                })
                .filter(CollaboratorToolResponse::visible)
                .toList();

        // Exclut les outils personnels masqués par le collaborateur.
        List<CollaboratorToolResponse> personalToolResponses =
                collaborator.getPersonalTools().stream()
                        .filter(PersonalTool::isVisible)
                        .map(tool -> new CollaboratorToolResponse(
                                "PERSONAL",
                                tool.getId(),
                                tool.getName(),
                                tool.getDescription(),
                                tool.getUrl(),
                                tool.isVisible(),
                                tool.getPosition()
                        ))
                        .toList();

        // Regroupe les outils officiels et personnels qui sont visibles.
        List<CollaboratorToolResponse> visibleTools =
                java.util.stream.Stream.concat(
                        officialToolResponses.stream(),
                        personalToolResponses.stream()
                ).toList();

        return collaboratorMapper.toPublicProfileResponse(collaborator, visibleTools);
    }

    /**
     * Recherche des collaborateurs à partir d'un terme ou d'une expression.
     *
     * @param query texte utilisé pour effectuer la recherche
     * @return liste des résultats convertis en réponses destinées à l'annuaire
     */
    public List<CollaboratorDirectoryResponse> searchCollaborators(String query) {
        return collaboratorRepository.search(query).stream()
                .map(collaboratorMapper::toDirectoryResponse)
                .toList();
    }

    /**
     * Met à jour les informations personnelles modifiables du profil d'un collaborateur.
     * Permet également d'ajouter ou de supprimer des tags sans créer de doublons.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @param request      données de mise à jour du profil
     * @return profil personnel actualisé
     */
    public CollaboratorPersonalProfileResponse updateMyProfile(
            String adIdentifier,
            CollaboratorProfileUpdateRequest request
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        // Un champ absent n'est pas modifié ; une valeur JSON null permet d'effacer le champ.
        if (request.presentation() != null) {
            collaborator.setPresentation(
                    request.presentation().isNull()
                            ? null
                            : request.presentation().asText()
            );
        }

        if (request.photoUrl() != null) {
            collaborator.setPhotoUrl(
                    request.photoUrl().isNull()
                            ? null
                            : request.photoUrl().asText()
            );
        }

        if (request.addTags() != null) {
            // Ajoute uniquement les tags qui ne sont pas déjà présents dans le profil.
            request.addTags().stream()
                    .map(this::toTag)
                    .filter(tag -> collaborator.getTags().stream()
                            .noneMatch(existing -> tagsMatch(existing, tag)))
                    .forEach(collaborator.getTags()::add);
        }

        if (request.removeTags() != null) {
            // Supprime les tags correspondant aux valeurs fournies, sans tenir compte de la casse.
            request.removeTags().stream()
                    .map(this::toTag)
                    .forEach(tag -> collaborator.getTags().removeIf(
                            existing -> tagsMatch(existing, tag)
                    ));
        }

        Collaborator savedCollaborator = collaboratorRepository.save(collaborator);

        // Recharge le profil personnel pour retourner une réponse incluant les outils actualisés.
        return getCollaboratorPersonalProfile(savedCollaborator.getAdIdentifier());
    }

    /**
     * Convertit une demande de mise à jour de tag en modèle Tag.
     * Les espaces superflus sont retirés du type et de la valeur.
     *
     * @param request données du tag à convertir
     * @return tag correspondant à la demande
     */
    private Tag toTag(TagUpdateRequest request) {
        return new Tag(request.type().trim(), request.value().trim());
    }

    /**
     * Vérifie si deux tags correspondent en comparant leur type et leur valeur sans tenir compte de la casse.
     *
     * @param first  premier tag à comparer
     * @param second second tag à comparer
     * @return true si les deux tags ont le même type et la même valeur, false sinon
     */
    private boolean tagsMatch(Tag first, Tag second) {
        return first.getType().equalsIgnoreCase(second.getType())
                && first.getValue().equalsIgnoreCase(second.getValue());
    }

    /**
     * Ajoute un outil personnel au profil d'un collaborateur.
     * Les valeurs par défaut de visibilité et de position sont appliquées si elles ne sont pas fournies.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @param request      informations de création de l'outil personnel
     * @return représentation de l'outil personnel créé
     */
    public CollaboratorToolResponse addPersonalTool(
            String adIdentifier,
            PersonalToolCreateRequest request
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        PersonalTool personalTool = new PersonalTool();
        personalTool.setName(request.name().trim());
        personalTool.setDescription(request.description());
        personalTool.setUrl(request.url().trim());
        personalTool.setVisible(request.visible() == null || request.visible());
        personalTool.setPosition(request.position() == null ? 0 : request.position());

        // Initialise la liste si aucun outil personnel n'est encore enregistré.
        if (collaborator.getPersonalTools() == null) {
            collaborator.setPersonalTools(new java.util.ArrayList<>());
        }

        collaborator.getPersonalTools().add(personalTool);

        collaboratorRepository.save(collaborator);

        return new CollaboratorToolResponse(
                "PERSONAL",
                personalTool.getId(),
                personalTool.getName(),
                personalTool.getDescription(),
                personalTool.getUrl(),
                personalTool.isVisible(),
                personalTool.getPosition()
        );
    }

    /**
     * Met à jour un outil personnel appartenant au collaborateur.
     * Seuls les champs fournis dans la demande sont modifiés.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @param toolId       identifiant de l'outil personnel à modifier
     * @param request      champs à mettre à jour
     * @return représentation actualisée de l'outil personnel
     * @throws IllegalArgumentException si l'outil n'existe pas ou si une valeur fournie est invalide
     */
    public CollaboratorToolResponse updatePersonalTool(
            String adIdentifier,
            String toolId,
            PersonalToolUpdateRequest request
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        // Recherche l'outil dans la liste des outils personnels du collaborateur.
        PersonalTool personalTool = collaborator.getPersonalTools().stream()
                .filter(tool -> tool.getId().equals(toolId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Personal tool not found: " + toolId
                ));

        if (request.name() != null) {
            // Une valeur JSON null ou un nom vide est refusé pour préserver le nom obligatoire.
            String name = request.name().isNull()
                    ? null
                    : request.name().asString();

            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Personal tool name cannot be blank");
            }

            personalTool.setName(name.trim());
        }

        if (request.description() != null) {
            // La description peut être explicitement définie à null pour être effacée.
            personalTool.setDescription(
                    request.description().isNull()
                            ? null
                            : request.description().asString()
            );
        }

        if (request.url() != null) {
            // Une valeur JSON null ou une URL vide est refusée.
            String url = request.url().isNull()
                    ? null
                    : request.url().asString();

            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("Personal tool URL cannot be blank");
            }

            personalTool.setUrl(url.trim());
        }

        if (request.visible() != null) {
            // La visibilité doit obligatoirement recevoir une valeur booléenne.
            if (request.visible().isNull()) {
                throw new IllegalArgumentException("Visibility cannot be null");
            }

            personalTool.setVisible(request.visible().booleanValue());
        }

        if (request.position() != null) {
            // La position doit être renseignée et ne peut pas être négative.
            if (request.position().isNull()) {
                throw new IllegalArgumentException("Position cannot be null");
            }

            int position = request.position().intValue();

            if (position < 0) {
                throw new IllegalArgumentException(
                        "Position must be greater than or equal to zero"
                );
            }

            personalTool.setPosition(position);
        }

        collaboratorRepository.save(collaborator);

        return new CollaboratorToolResponse(
                "PERSONAL",
                personalTool.getId(),
                personalTool.getName(),
                personalTool.getDescription(),
                personalTool.getUrl(),
                personalTool.isVisible(),
                personalTool.getPosition()
        );
    }

    /**
     * Supprime un outil personnel du profil d'un collaborateur.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @param toolId       identifiant de l'outil personnel à supprimer
     * @throws IllegalArgumentException si aucun outil personnel ne correspond à cet identifiant
     */
    public void deletePersonalTool(String adIdentifier, String toolId) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        // Supprime l'outil correspondant et indique si une suppression a effectivement eu lieu.
        boolean removed = collaborator.getPersonalTools()
                .removeIf(tool -> tool.getId().equals(toolId));

        if (!removed) {
            throw new IllegalArgumentException(
                    "Personal tool not found: " + toolId
            );
        }

        collaboratorRepository.save(collaborator);
    }

    /**
     * Remplace les préférences du collaborateur pour les outils officiels.
     * Vérifie l'absence de doublons et s'assure que chaque outil référencé existe dans le catalogue.
     *
     * @param adIdentifier identifiant Active Directory du collaborateur
     * @param requests     liste des préférences à enregistrer
     * @throws IllegalArgumentException si un identifiant est dupliqué ou ne correspond pas à un outil officiel
     */
    public void updateToolPreferences(
            String adIdentifier,
            List<ToolPreferenceUpdateRequest> requests
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        // Un même outil ne peut apparaître qu'une seule fois dans la demande.
        Set<String> toolIds = new HashSet<>();

        for (ToolPreferenceUpdateRequest request : requests) {
            if (!toolIds.add(request.toolId())) {
                throw new IllegalArgumentException(
                        "Duplicate tool preference: " + request.toolId()
                );
            }
        }

        // Récupère les identifiants des outils existants dans le catalogue officiel.
        List<String> officialToolIds = toolRepository.findAll().stream()
                .map(Tool::getId)
                .toList();

        // Refuse toute préférence faisant référence à un outil absent du catalogue officiel.
        for (String toolId : toolIds) {
            if (!officialToolIds.contains(toolId)) {
                throw new IllegalArgumentException(
                        "Official tool not found: " + toolId
                );
            }
        }

        // Construit une nouvelle liste de préférences à partir des données reçues.
        List<ToolPreference> preferences = requests.stream()
                .map(request -> new ToolPreference(
                        request.toolId(),
                        request.visible(),
                        request.position()
                ))
                .toList();

        // Remplace les préférences existantes par la liste fournie.
        collaborator.setToolPreferences(new ArrayList<>(preferences));

        collaboratorRepository.save(collaborator);
    }
}