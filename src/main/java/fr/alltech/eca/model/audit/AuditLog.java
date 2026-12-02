package fr.alltech.eca.model.audit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Représente une entrée du journal d'audit,
 * permettant de tracer les modifications effectuées sur les données de l'application.
 */
@Document(collection = "audit_logs")
public class AuditLog {

    /**
     * Identifiant unique de l'entrée du journal d'audit dans MongoDB.
     */
    @Id
    private String id;

    /**
     * Type de l'entité concernée par la modification.
     */
    @NotBlank
    private String entityType;

    /**
     * Identifiant de l'entité concernée par la modification.
     */
    @NotBlank
    private String entityId;

    /**
     * Nom du champ modifié, lorsque l'action concerne un champ spécifique.
     */
    private String fieldName;

    /**
     * Valeur du champ avant la modification.
     */
    private String oldValue;

    /**
     * Valeur du champ après la modification.
     */
    private String newValue;

    /**
     * Identifiant AD de l'utilisateur à l'origine de la modification.
     */
    @NotBlank
    private String changedBy;

    /**
     * Date et heure de la modification, initialisées à l'instant de création de l'entrée.
     */
    @NotNull
    private Instant changedAt = Instant.now();

    /**
     * Type d'action effectuée sur l'entité (par exemple : création, modification ou suppression).
     */
    @NotBlank
    private String action;

    /**
     * Constructeur par défaut utilisé notamment par les mécanismes de persistance.
     */
    public AuditLog() {
    }

    /**
     * Crée une entrée du journal d'audit à partir des informations de la modification.
     *
     * @param id         identifiant de l'entrée d'audit
     * @param entityType type de l'entité concernée
     * @param entityId   identifiant de l'entité concernée
     * @param fieldName  nom du champ modifié, le cas échéant
     * @param oldValue   valeur avant modification
     * @param newValue   valeur après modification
     * @param changedBy  identifiant de l'utilisateur à l'origine de la modification
     * @param changedAt  date et heure de la modification
     * @param action     type d'action effectuée
     */
    public AuditLog(
            String id,
            String entityType,
            String entityId,
            String fieldName,
            String oldValue,
            String newValue,
            String changedBy,
            Instant changedAt,
            String action
    ) {
        this.id = id;
        this.entityType = entityType;
        this.entityId = entityId;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
        this.action = action;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Instant changedAt) {
        this.changedAt = changedAt;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}