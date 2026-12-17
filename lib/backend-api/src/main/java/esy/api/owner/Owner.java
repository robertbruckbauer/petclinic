package esy.api.owner;

import com.fasterxml.jackson.annotation.JsonProperty;
import esy.api.pet.Pet;
import esy.api.pet.PetItem;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import esy.rest.NullOrNotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "owner", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"name"})
})
public final class Owner extends JsonJpaEntity<Owner> {

    // tag::properties[]
    @NotBlank
    @Column(name = "name")
    @Getter
    @JsonProperty
    private String name;

    @NullOrNotBlank
    @Column(name = "title")
    @Getter
    @JsonProperty
    private @Nullable String title;

    @NotBlank
    @Column(name = "address")
    @Getter
    @JsonProperty
    private String address;

    @NotNull
    @Column(name = "contact")
    @Getter
    @JsonProperty
    private String contact;

    @OneToMany(
            fetch = FetchType.LAZY,
            mappedBy = "owner",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Getter(value = AccessLevel.NONE)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Set<Pet> allPet;
    // end::properties[]

    Owner() {
        super();
        this.name = "";
        this.title = null;
        this.address = "";
        this.contact = "";
        this.allPet = new LinkedHashSet<>();
    }

    Owner(final Long version, final UUID id) {
        super(version, id);
        this.name = "";
        this.title = null;
        this.address = "";
        this.contact = "";
        this.allPet = new LinkedHashSet<>();
    }

    @Override
    public String toString() {
        return super.toString() + ",name='" + name + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Owner that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.name.equals(that.name) &&
                Objects.equals(this.title, that.title) &&
                this.address.equals(that.address) &&
                this.contact.equals(that.contact) &&
                this.allPet.equals(that.allPet);
    }

    @Override
    public Owner withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Owner(getVersion(), id).merge(this);
        }
    }

    @Override
    public Owner merge(final Owner that) {
        this.name = that.name;
        this.title = that.title;
        this.address = that.address;
        this.contact = that.contact;
        this.allPet = new LinkedHashSet<>(that.allPet);
        return this;
    }

    @Override
    protected void extraJson(final Map<String, Object> allExtra) {
        allExtra.put("allPetItem", allPet.stream()
                .map(PetItem::fromValue)
                .collect(Collectors.toSet()));
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Owner fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Owner.class);
    }
}
