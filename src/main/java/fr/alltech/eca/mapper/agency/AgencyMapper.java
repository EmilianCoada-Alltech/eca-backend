package fr.alltech.eca.mapper.agency;

import fr.alltech.eca.dto.agency.AgencyAddressResponse;
import fr.alltech.eca.dto.agency.AgencyResponse;
import fr.alltech.eca.dto.agency.GeoLocationResponse;
import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import org.springframework.stereotype.Component;

/**
 * Assure la conversion des modèles d'agence en DTO destinés aux réponses de l'API.
 */
@Component
public class AgencyMapper {

    /**
     * Convertit une agence en DTO de réponse, y compris son adresse
     * et ses coordonnées géographiques.
     *
     * @param agency agence à convertir
     * @return DTO contenant les informations de l'agence, ou null si l'agence est null
     */
    public AgencyResponse toResponse(Agency agency) {
        if (agency == null) {
            return null;
        }

        return new AgencyResponse(
                agency.getId(),
                agency.getName(),
                toAddressResponse(agency.getAddress()),
                toGeoLocationResponse(agency.getLocation())
        );
    }

    /**
     * Convertit l'adresse d'une agence en DTO de réponse.
     *
     * @param address adresse à convertir
     * @return DTO contenant les informations de l'adresse, ou null si l'adresse est null
     */
    private AgencyAddressResponse toAddressResponse(AgencyAddress address) {
        if (address == null) {
            return null;
        }

        return new AgencyAddressResponse(
                address.getStreetAddress(),
                address.getPostalCode(),
                address.getCity()
        );
    }

    /**
     * Convertit les coordonnées géographiques d'une agence en DTO de réponse.
     *
     * @param location coordonnées géographiques à convertir
     * @return DTO contenant la latitude et la longitude, ou null si les coordonnées sont null
     */
    private GeoLocationResponse toGeoLocationResponse(GeoLocation location) {
        if (location == null) {
            return null;
        }

        return new GeoLocationResponse(
                location.getLatitude(),
                location.getLongitude()
        );
    }
}