package fr.alltech.eca.model.agency;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Représente les coordonnées géographiques d'une agence.
 */
public class GeoLocation {

    /**
     * Latitude géographique, comprise entre -90 et 90 degrés.
     */
    @NotNull
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;

    /**
     * Longitude géographique, comprise entre -180 et 180 degrés.
     */
    @NotNull
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;

    /**
     * Constructeur par défaut utilisé notamment par les mécanismes de persistance.
     */
    public GeoLocation() {
    }

    /**
     * Crée des coordonnées géographiques à partir d'une latitude et d'une longitude.
     *
     * @param latitude  latitude géographique, comprise entre -90 et 90 degrés
     * @param longitude longitude géographique, comprise entre -180 et 180 degrés
     */
    public GeoLocation(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}