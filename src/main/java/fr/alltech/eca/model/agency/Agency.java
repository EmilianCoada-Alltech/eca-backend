package fr.alltech.eca.model.agency;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Représente une agence Alltech enregistrée dans la collection MongoDB "agencies".
 */
@Document(collection = "agencies")
public class Agency {

    /**
     * Identifiant unique de l'agence dans MongoDB.
     */
    @Id
    private String id;

    /**
     * Nom de l'agence.
     */
    @NotBlank
    private String name;

    /**
     * Adresse postale de l'agence, qui doit être renseignée et valide.
     */
    @NotNull
    @Valid
    private AgencyAddress address;

    /**
     * Coordonnées géographiques de l'agence, lorsqu'elles sont disponibles.
     */
    @Valid
    private GeoLocation location;

    /**
     * Constructeur par défaut utilisé notamment par les mécanismes de persistance.
     */
    public Agency() {
    }

    /**
     * Crée une agence à partir de ses informations principales.
     *
     * @param id       identifiant de l'agence
     * @param name     nom de l'agence
     * @param address  adresse postale de l'agence
     * @param location coordonnées géographiques de l'agence
     */
    public Agency(String id, String name, AgencyAddress address, GeoLocation location) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AgencyAddress getAddress() {
        return address;
    }

    public void setAddress(AgencyAddress address) {
        this.address = address;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public void setLocation(GeoLocation location) {
        this.location = location;
    }
}