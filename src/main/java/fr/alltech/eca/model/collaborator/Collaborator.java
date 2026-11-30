package fr.alltech.eca.model.collaborator;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an Alltech collaborator and their ECA profile.
 */
@Document(collection = "collaborators")
public class Collaborator {

    @Id
    @NotBlank
    private String adIdentifier;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String agencyCode;

    private String presentation;
    private String photoUrl;

    private boolean onboardingCompleted = false;

    @Valid
    private List<Tag> tags = new ArrayList<>();

    @Valid
    private List<ToolPreference> toolPreferences = new ArrayList<>();

    @Valid
    private List<PersonalTool> personalTools = new ArrayList<>();

    public Collaborator() {
    }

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

    public void setTags(List<Tag> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    public List<ToolPreference> getToolPreferences() {
        return toolPreferences;
    }

    public void setToolPreferences(List<ToolPreference> toolPreferences) {
        this.toolPreferences = toolPreferences != null
                ? toolPreferences
                : new ArrayList<>();
    }

    public List<PersonalTool> getPersonalTools() {
        return personalTools;
    }

    public void setPersonalTools(List<PersonalTool> personalTools) {
        this.personalTools = personalTools != null
                ? personalTools
                : new ArrayList<>();
    }
}
