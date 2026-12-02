package fr.alltech.eca.model.audit;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires du modèle {@link AuditLog}.
 *
 * <p>Vérifie l'initialisation des propriétés d'une entrée d'audit,
 * la gestion des champs facultatifs et la mise à jour de la date de modification.</p>
 */
class AuditLogTest {

    /**
     * Vérifie qu'une entrée d'audit est créée avec toutes ses propriétés renseignées.
     *
     * <p>Les informations sur l'entité, le champ modifié, les anciennes et nouvelles
     * valeurs, l'auteur, la date et le type d'action doivent être conservées.</p>
     */
    @Test
    void shouldCreateAuditLogWithAllFields() {
        Instant changedAt = Instant.parse("2026-11-25T10:30:00Z");

        AuditLog auditLog = new AuditLog(
                "audit-123",
                "Collaborator",
                "collaborator-123",
                "presentation",
                "Previous presentation",
                "Updated presentation",
                "admin-123",
                changedAt,
                "UPDATE"
        );

        assertThat(auditLog.getId()).isEqualTo("audit-123");
        assertThat(auditLog.getEntityType()).isEqualTo("Collaborator");
        assertThat(auditLog.getEntityId()).isEqualTo("collaborator-123");
        assertThat(auditLog.getFieldName()).isEqualTo("presentation");
        assertThat(auditLog.getOldValue()).isEqualTo("Previous presentation");
        assertThat(auditLog.getNewValue()).isEqualTo("Updated presentation");
        assertThat(auditLog.getChangedBy()).isEqualTo("admin-123");
        assertThat(auditLog.getChangedAt()).isEqualTo(changedAt);
        assertThat(auditLog.getAction()).isEqualTo("UPDATE");
    }

    /**
     * Vérifie que les champs facultatifs peuvent être initialisés à null.
     *
     * <p>Dans ce cas, le champ concerné et les valeurs avant/après modification
     * doivent rester null.</p>
     */
    @Test
    void shouldAllowOptionalFieldsToBeNull() {
        AuditLog auditLog = new AuditLog(
                "audit-456",
                "Collaborator",
                "collaborator-123",
                null,
                null,
                null,
                "admin-123",
                Instant.parse("2026-11-25T10:30:00Z"),
                "DELETE"
        );

        assertThat(auditLog.getFieldName()).isNull();
        assertThat(auditLog.getOldValue()).isNull();
        assertThat(auditLog.getNewValue()).isNull();
    }

    /**
     * Vérifie que la date de modification d'une entrée d'audit peut être mise à jour.
     */
    @Test
    void shouldUpdateChangedAt() {
        AuditLog auditLog = new AuditLog();

        Instant changedAt = Instant.parse("2026-11-25T10:30:00Z");

        auditLog.setChangedAt(changedAt);

        assertThat(auditLog.getChangedAt()).isEqualTo(changedAt);
    }
}