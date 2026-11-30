package fr.alltech.eca.dto.agency;

public record AgencyAddressResponse(
        String streetAddress,
        String postalCode,
        String city
) {
}