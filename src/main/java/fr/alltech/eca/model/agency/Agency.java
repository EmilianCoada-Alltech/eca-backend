package fr.alltech.eca.model.agency;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "agencies")
public class Agency {

    @Id
    private String id;

    @NotBlank
    private String name;

    @NotNull
    @Valid
    private AgencyAddress address;

    @Valid
    private GeoLocation location;

    public Agency() {
    }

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
