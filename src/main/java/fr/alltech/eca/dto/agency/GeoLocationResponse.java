package fr.alltech.eca.dto.agency;

/**
 * Représente les coordonnées géographiques d'une agence.
 *
 * @param latitude  latitude géographique de l'agence
 * @param longitude longitude géographique de l'agence
 */
public record GeoLocationResponse(
        Double latitude,
        Double longitude
) {
}