package esy.api.shared;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.jspecify.annotations.Nullable;

import java.util.regex.Pattern;

@Embeddable
@EqualsAndHashCode
@ToString
public final class Address {

    @NotBlank
    @Column(name = "street")
    @Getter
    @JsonProperty
    private String street;

    @NotBlank
    @Column(name = "zip")
    @Getter
    @JsonProperty
    private String zip;

    @NotBlank
    @Column(name = "city")
    @Getter
    @JsonProperty
    private String city;

    @NotBlank
    @Column(name = "country")
    @Getter
    @JsonProperty
    private String country;

    Address() {
        this.street = "";
        this.zip = "";
        this.city = "";
        this.country = "";
    }

    public static @Nullable Address of(@Nullable final String value, final char delimiter) {
        if (value == null) {
            return null;
        }
        final var allSegment = value.split(Pattern.quote(String.valueOf(delimiter)), -1);
        if (allSegment.length != 4) {
            throw new IllegalArgumentException(
                    "Address value must contain exactly four segments separated by '" + delimiter + "'");
        }
        final var street = allSegment[0].trim();
        if (street.isEmpty()) {
            throw new IllegalArgumentException("Address segment street must not be blank");
        }
        final var zip = allSegment[1].trim();
        if (zip.isEmpty()) {
            throw new IllegalArgumentException("Address segment zip must not be blank");
        }
        final var city = allSegment[2].trim();
        if (city.isEmpty()) {
            throw new IllegalArgumentException("Address segment city must not be blank");
        }
        final var country = allSegment[3].trim();
        if (country.isEmpty()) {
            throw new IllegalArgumentException("Address segment country must not be blank");
        }
        final var address = new Address();
        address.street = street;
        address.zip = zip;
        address.city = city;
        address.country = country;
        return address;
    }
}
