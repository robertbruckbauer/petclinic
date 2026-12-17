package esy.api.owner;

import com.fasterxml.jackson.annotation.JsonProperty;
import esy.api.pet.Pet;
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
public class OwnerItem implements JsonJpaItem<UUID> {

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

    private OwnerItem() {
        this.value = null;
        this.text = "";
    }

    private OwnerItem(final Owner value) {
        this.value = value.getId();
        this.text = value.getName();
    }

    @Override
    public String toString() {
        return text;
    }

    public static OwnerItem fromValue(final @Nullable Owner value) {
        if (value != null) {
            return new OwnerItem(value);
        } else {
            return new OwnerItem();
        }
    }

    public static OwnerItem fromValue(final @Nullable Pet value) {
        if (value != null && value.getOwner() != null) {
            return new OwnerItem(value.getOwner());
        } else {
            return new OwnerItem();
        }
    }
}
