package fr.alltech.eca.model.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Représente une notification destinée à un collaborateur.
 * Les notifications sont enregistrées dans la collection MongoDB "notifications".
 */
@Document(collection = "notifications")
public class Notification {

    /**
     * Identifiant unique de la notification.
     */
    @Id
    @NotBlank
    private String id;

    /**
     * Identifiant du collaborateur destinataire de la notification.
     */
    @NotBlank
    private String collaboratorId;

    /**
     * Type de notification, permettant d'en identifier la nature.
     */
    @NotBlank
    private String type;

    /**
     * Contenu du message affiché au collaborateur.
     */
    @NotBlank
    private String message;

    /**
     * Indique si le collaborateur a déjà consulté la notification.
     */
    private boolean read = false;

    /**
     * Date et heure de création de la notification, initialisées à l'instant courant.
     */
    @NotNull
    private Instant createdAt = Instant.now();

    /**
     * Constructeur par défaut utilisé notamment lors de la désérialisation.
     */
    public Notification() {
    }

    /**
     * Crée une notification non lue, avec une date de création initialisée automatiquement.
     *
     * @param id             identifiant unique de la notification
     * @param collaboratorId identifiant du collaborateur destinataire
     * @param type           type de notification
     * @param message        contenu du message
     */
    public Notification(String id, String collaboratorId, String type, String message) {
        this.id = id;
        this.collaboratorId = collaboratorId;
        this.type = type;
        this.message = message;
    }

    /**
     * Crée une notification en définissant explicitement son état de lecture et sa date de création.
     *
     * @param id             identifiant unique de la notification
     * @param collaboratorId identifiant du collaborateur destinataire
     * @param type           type de notification
     * @param message        contenu du message
     * @param read           indique si la notification a été consultée
     * @param createdAt      date et heure de création
     */
    public Notification(
            String id,
            String collaboratorId,
            String type,
            String message,
            boolean read,
            Instant createdAt
    ) {
        this.id = id;
        this.collaboratorId = collaboratorId;
        this.type = type;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCollaboratorId() {
        return collaboratorId;
    }

    public void setCollaboratorId(String collaboratorId) {
        this.collaboratorId = collaboratorId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}