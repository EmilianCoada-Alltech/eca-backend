package fr.alltech.eca.dto.agency;

/**
 * Représente les informations d'une agence renvoyées par l'API.
 *
 * @param id       identifiant unique de l'agence
 * @param name     nom de l'agence
 * @param address  adresse postale de l'agence
 * @param location coordonnées géographiques de l'agence
 */
public record AgencyResponse(
        String id,
        String name,
        AgencyAddressResponse address,
        GeoLocationResponse location
) {
}