
package fr.alltech.eca.model.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "notifications")
public class Notification {

    @Id
    @NotBlank
    private String id;

    @NotBlank
    private String collaboratorId;

    @NotBlank
    private String type;

    @NotBlank
    private String message;

    private boolean read = false;

    @NotNull
    private Instant createdAt = Instant.now();

    public Notification() {
    }

    public Notification(String id, String collaboratorId, String type, String message) {
        this.id = id;
        this.collaboratorId = collaboratorId;
        this.type = type;
        this.message = message;
    }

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
