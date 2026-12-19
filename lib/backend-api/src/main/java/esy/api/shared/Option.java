package esy.api.shared;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Embeddable
@EqualsAndHashCode
@ToString
public final class Option implements Comparable<Option> {

    @NotBlank
    @Column(name = "key")
    @Getter
    @JsonProperty
    private String key;

    @NotBlank
    @Column(name = "value")
    @Getter
    @JsonProperty
    private String value;

    Option() {
        this.key = "";
        this.value = "";
    }

    @Override
    public int compareTo(final Option that) {
        final var byKey = this.key.compareTo(that.key);
        if (byKey != 0) {
            return byKey;
        }
        return this.value.compareTo(that.value);
    }
}
