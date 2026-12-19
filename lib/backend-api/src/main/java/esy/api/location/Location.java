package esy.api.location;

import com.fasterxml.jackson.annotation.JsonProperty;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.*;

@Entity
@Table(name = "location", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"external_id"})
})
public final class Location extends JsonJpaEntity<Location> {

    // tag::properties[]
    @NotBlank
    @Column(name = "external_id")
    @Getter
    @JsonProperty
    private String externalId;
    // end::properties[]

    Location() {
        super();
        this.externalId = "";
    }

    Location(final Long version, final UUID id) {
        super(version, id);
        this.externalId = "";
    }

    @Override
    public String toString() {
        return super.toString() + ",externalId='" + externalId + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Location that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return Objects.equals(this.externalId, that.externalId);
    }

    @Override
    public Location withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Location(getVersion(), id).merge(this);
        }
    }

    @Override
    public Location merge(final Location that) {
        this.externalId = that.externalId;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Location fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Location.class);
    }
}
