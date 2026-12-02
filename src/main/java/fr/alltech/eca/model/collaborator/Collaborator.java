package fr.alltech.eca.model.collaborator;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un collaborateur Alltech et son profil dans l'application ECA.
 * Regroupe ses informations personnelles, ses tags et ses préférences d'utilisation des outils.
 */
@Document(collection = "collaborators")
public class Collaborator {

    /**
     * Identifiant AD unique du collaborateur, utilisé comme identifiant du document MongoDB.
     */
    @Id
    @NotBlank
    private String adIdentifier;

    /**
     * Prénom du collaborateur.
     */
    @NotBlank
    private String firstName;

    /**
     * Nom de famille du collaborateur.
     */
    @NotBlank
    private String lastName;

    /**
     * Adresse e-mail professionnelle du collaborateur.
     */
    @NotBlank
    @Email
    private String email;

    /**
     * Code de l'agence à laquelle le collaborateur est rattaché.
     */
    @NotBlank
    private String agencyCode;

    /**
     * Présentation personnelle renseignée par le collaborateur.
     */
    private String presentation;

    /**
     * URL de la photo de profil du collaborateur.
     */
    private String photoUrl;

    /**
     * Indique si le collaborateur a terminé son parcours d'intégration dans ECA.
     */
    private boolean onboardingCompleted = false;

    /**
     * Liste des tags associés au profil : professions, clients, missions et sujets de sollicitation.
     */
    @Valid
    private List<Tag> tags = new ArrayList<>();

    /**
     * Préférences d'affichage et ordre des outils officiels pour ce collaborateur.
     */
    @Valid
    private List<ToolPreference> toolPreferences = new ArrayList<>();

    /**
     * Liste des outils personnels ajoutés par le collaborateur.
     */
    @Valid
    private List<PersonalTool> personalTools = new ArrayList<>();

    /**
     * Constructeur par défaut utilisé notamment par les mécanismes de persistance.
     */
    public Collaborator() {
    }

    /**
     * Crée un collaborateur à partir de ses informations professionnelles principales.
     *
     * @param adIdentifier identifiant AD du collaborateur
     * @param firstName    prénom du collaborateur
     * @param lastName     nom de famille du collaborateur
     * @param email        adresse e-mail professionnelle du collaborateur
     * @param agencyCode   code de l'agence de rattachement
     */
    public Collaborator(
            String adIdentifier,
            String firstName,
            String lastName,
            String email,
            String agencyCode
    ) {
        this.adIdentifier = adIdentifier;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.agencyCode = agencyCode;
    }

    public String getAdIdentifier() {
        return adIdentifier;
    }

    public void setAdIdentifier(String adIdentifier) {
        this.adIdentifier = adIdentifier;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAgencyCode() {
        return agencyCode;
    }

    public void setAgencyCode(String agencyCode) {
        this.agencyCode = agencyCode;
    }

    public String getPresentation() {
        return presentation;
    }

    public void setPresentation(String presentation) {
        this.presentation = presentation;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }

    public void setOnboardingCompleted(boolean onboardingCompleted) {
        this.onboardingCompleted = onboardingCompleted;
    }

    public List<Tag> getTags() {
        return tags;
    }

    /**
     * Met à jour les tags du collaborateur.
     * Remplace une liste null par une liste vide afin de préserver un état cohérent.
     *
     * @param tags nouvelle liste de tags
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    public List<ToolPreference> getToolPreferences() {
        return toolPreferences;
    }

    /**
     * Met à jour les préférences d'affichage des outils officiels.
     * Remplace une liste null par une liste vide afin de préserver un état cohérent.
     *
     * @param toolPreferences nouvelle liste de préférences
     */
    public void setToolPreferences(List<ToolPreference> toolPreferences) {
        this.toolPreferences = toolPreferences != null
                ? toolPreferences
                : new ArrayList<>();
    }

    public List<PersonalTool> getPersonalTools() {
        return personalTools;
    }

    /**
     * Met à jour la liste des outils personnels du collaborateur.
     * Remplace une liste null par une liste vide afin de préserver un état cohérent.
     *
     * @param personalTools nouvelle liste d'outils personnels
     */
    public void setPersonalTools(List<PersonalTool> personalTools) {
        this.personalTools = personalTools != null
                ? personalTools
                : new ArrayList<>();
    }
}