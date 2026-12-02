package fr.alltech.eca.model.agency;

import jakarta.validation.constraints.NotBlank;

/**
 * Représente l'adresse postale d'une agence.
 */
public class AgencyAddress {

    /**
     * Numéro et nom de la voie de l'agence.
     */
    @NotBlank
    private String streetAddress;

    /**
     * Code postal de la commune où se situe l'agence.
     */
    @NotBlank
    private String postalCode;

    /**
     * Ville dans laquelle se situe l'agence.
     */
    @NotBlank
    private String city;

    /**
     * Constructeur par défaut utilisé notamment par les mécanismes de persistance.
     */
    public AgencyAddress() {
    }

    /**
     * Crée une adresse à partir de ses différentes composantes.
     *
     * @param streetAddress numéro et nom de la voie
     * @param postalCode    code postal
     * @param city          ville
     */
    public AgencyAddress(String streetAddress, String postalCode, String city) {
        this.streetAddress = streetAddress;
        this.postalCode = postalCode;
        this.city = city;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}