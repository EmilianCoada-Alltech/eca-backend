package fr.alltech.eca.dto.agency;

public record AgencyResponse(
        String id,
        String name,
        AgencyAddressResponse address,
        GeoLocationResponse location
) {
}