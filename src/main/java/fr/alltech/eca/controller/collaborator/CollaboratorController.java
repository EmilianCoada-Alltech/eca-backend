package fr.alltech.eca.controller.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.tool.PersonalToolUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.ToolPreferenceUpdateRequest;
import fr.alltech.eca.dto.tool.PersonalToolCreateRequest;
import fr.alltech.eca.service.collaborator.CollaboratorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Expose les endpoints permettant de consulter et de gérer
 * les profils des collaborateurs ainsi que leurs outils.
 */
@RestController
@RequestMapping("/api/collaborators")
public class CollaboratorController {

    private final CollaboratorService collaboratorService;

    public CollaboratorController(CollaboratorService collaboratorService) {
        this.collaboratorService = collaboratorService;
    }

    /**
     * Récupère le profil personnel du collaborateur authentifié.
     *
     * @param principal principal contenant l'identité du collaborateur connecté
     * @return le profil personnel du collaborateur
     */
    @GetMapping("/me")
    public CollaboratorPersonalProfileResponse getMyProfile(Principal principal) {
        // Identifiant AD du collaborateur authentifié.
        // Le fallback "cxavier" est temporaire et utilisé uniquement pour les tests locaux avec Postman,
        // lorsque le mécanisme d'authentification externe n'est pas disponible.
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.getCollaboratorPersonalProfile(adIdentifier);
    }

    /**
     * Recherche des collaborateurs dans l'annuaire.
     *
     * @param q terme ou expression de recherche, vide par défaut
     * @return liste des collaborateurs correspondant aux critères de recherche
     */
    @GetMapping("/search")
    public List<CollaboratorDirectoryResponse> searchCollaborators(
            @RequestParam(defaultValue = "") String q
    ) {
        return collaboratorService.searchCollaborators(q);
    }

    /**
     * Récupère le profil public d'un collaborateur à partir de son identifiant.
     *
     * @param id identifiant du collaborateur recherché
     * @return le profil public du collaborateur
     */
    @GetMapping("/{id}")
    public CollaboratorPublicProfileResponse getCollaboratorPublicProfile(
            @PathVariable String id
    ) {
        return collaboratorService.getCollaboratorPublicProfile(id);
    }

    /**
     * Met à jour le profil personnel du collaborateur authentifié.
     *
     * @param principal principal contenant l'identité du collaborateur connecté
     * @param request   données à modifier dans le profil
     * @return le profil personnel mis à jour
     */
    @PatchMapping("/me")
    public CollaboratorPersonalProfileResponse updateMyProfile(
            Principal principal,
            @Valid @RequestBody CollaboratorProfileUpdateRequest request
    ) {
        // Identifiant AD du collaborateur authentifié.
        // Le fallback "cxavier" est temporaire et utilisé uniquement pour les tests locaux avec Postman,
        // lorsque le mécanisme d'authentification externe n'est pas disponible.
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.updateMyProfile(adIdentifier, request);
    }

    /**
     * Ajoute un outil personnel au profil du collaborateur authentifié.
     *
     * @param principal principal contenant l'identité du collaborateur connecté
     * @param request   informations de l'outil personnel à créer
     * @return l'outil personnel créé
     */
    @PostMapping("/me/personal-tools")
    public CollaboratorToolResponse addPersonalTool(
            Principal principal,
            @Valid @RequestBody PersonalToolCreateRequest request
    ) {
        // Identifiant AD du collaborateur authentifié.
        // Le fallback "cxavier" est temporaire et utilisé uniquement pour les tests locaux avec Postman,
        // lorsque le mécanisme d'authentification externe n'est pas disponible.
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.addPersonalTool(adIdentifier, request);
    }

    /**
     * Modifie les informations d'un outil personnel du collaborateur authentifié.
     *
     * @param principal principal contenant l'identité du collaborateur connecté
     * @param toolId    identifiant de l'outil personnel à modifier
     * @param request   propriétés de l'outil à mettre à jour
     * @return l'outil personnel mis à jour
     */
    @PatchMapping("/me/personal-tools/{toolId}")
    public CollaboratorToolResponse updatePersonalTool(
            Principal principal,
            @PathVariable String toolId,
            @Valid @RequestBody PersonalToolUpdateRequest request
    ) {
        // Identifiant AD du collaborateur authentifié.
        // Le fallback "cxavier" est temporaire et utilisé uniquement pour les tests locaux avec Postman,
        // lorsque le mécanisme d'authentification externe n'est pas disponible.
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.updatePersonalTool(
                adIdentifier,
                toolId,
                request
        );
    }

    /**
     * Supprime un outil personnel du profil du collaborateur authentifié.
     *
     * @param principal principal contenant l'identité du collaborateur connecté
     * @param toolId    identifiant de l'outil personnel à supprimer
     */
    @DeleteMapping("/me/personal-tools/{toolId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePersonalTool(
            Principal principal,
            @PathVariable String toolId
    ) {

        // Identifiant AD du collaborateur authentifié.
        // Le fallback "cxavier" est temporaire et utilisé uniquement pour les tests locaux avec Postman,
        // lorsque le mécanisme d'authentification externe n'est pas disponible.
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        collaboratorService.deletePersonalTool(adIdentifier, toolId);
    }

    /**
     * Met à jour les préférences d'affichage et l'ordre des outils officiels
     * du collaborateur authentifié.
     *
     * @param principal principal contenant l'identité du collaborateur connecté
     * @param requests  liste des préférences à appliquer aux outils
     */
    @PutMapping("/me/tool-preferences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateToolPreferences(
            Principal principal,
            @Valid @RequestBody List<@Valid ToolPreferenceUpdateRequest> requests
    ) {
        // Identifiant AD du collaborateur authentifié.
        // Le fallback "cxavier" est temporaire et utilisé uniquement pour les tests locaux avec Postman,
        // lorsque le mécanisme d'authentification externe n'est pas disponible.
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        collaboratorService.updateToolPreferences(
                adIdentifier,
                requests
        );
    }
}