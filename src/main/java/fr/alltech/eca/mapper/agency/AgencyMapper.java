package fr.alltech.eca.mapper.agency;

import fr.alltech.eca.dto.agency.AgencyAddressResponse;
import fr.alltech.eca.dto.agency.AgencyResponse;
import fr.alltech.eca.dto.agency.GeoLocationResponse;
import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import org.springframework.stereotype.Component;

@Component
public class AgencyMapper {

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