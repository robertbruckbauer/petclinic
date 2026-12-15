package esy.api.clinic;

import com.fasterxml.jackson.annotation.JsonProperty;
import esy.rest.JsonJpaItem;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Transient;
import java.util.UUID;

@Embeddable
@EqualsAndHashCode
public class VetItem implements JsonJpaItem<UUID> {

    // tag::properties[]
    @Transient
    @Getter
    @JsonProperty
    private final @Nullable UUID value;

    @Column(name = "text")
    @Getter
    @JsonProperty
    private final String text;
    // end::properties[]

    private VetItem() {
        this.value = null;
        this.text = "";
    }

    private VetItem(final Vet value) {
        this.value = value.getId();
        this.text = value.getName();
    }

    @Override
    public String toString() {
        return text;
    }

    public static VetItem fromValue(final @Nullable Vet value) {
        if (value != null) {
            return new VetItem(value);
        } else {
            return new VetItem();
        }
    }
}
