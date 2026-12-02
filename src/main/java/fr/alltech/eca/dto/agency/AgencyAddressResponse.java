package fr.alltech.eca.dto.agency;

/**
 * Représente l'adresse d'une agence dans les réponses de l'API.
 *
 * @param streetAddress adresse postale (numéro et nom de voie)
 * @param postalCode    code postal de l'agence
 * @param city          ville dans laquelle se situe l'agence
 */
public record AgencyAddressResponse(
        String streetAddress,
        String postalCode,
        String city
) {
}