package esy.api.clinic;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.*;

@Entity
@Table(name = "vet", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"name"})
})
public final class Vet extends JsonJpaEntity<Vet> {

    // tag::properties[]
    @NotBlank
    @Column(name = "name")
    @Getter
    @JsonProperty
    private String name;

    @ElementCollection(
            fetch = FetchType.EAGER)
    @CollectionTable(
            name = "vet_skill",
            joinColumns = @JoinColumn(name = "id"))
    @Column(name = "skill")
    @Getter
    @JsonProperty
    private SortedSet<@NotBlank String> allSkill;

    @ElementCollection(
            fetch = FetchType.EAGER)
    @CollectionTable(
            name = "vet_species",
            joinColumns = @JoinColumn(name = "id"))
    @Column(name = "species")
    @Getter
    @JsonProperty
    private SortedSet<@NotBlank String> allSpecies;
    // end::properties[]

    Vet() {
        super();
        this.name = "";
        this.allSkill = new TreeSet<>();
        this.allSpecies = new TreeSet<>();
    }

    Vet(final Long version, final UUID id) {
        super(version, id);
        this.name = "";
        this.allSkill = new TreeSet<>();
        this.allSpecies = new TreeSet<>();
    }

    @Override
    public String toString() {
        return super.toString() + ",name='" + name + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Vet that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.name.equals(that.name)&&
                this.allSkill.equals(that.allSkill)&&
                this.allSpecies.equals(that.allSpecies);
    }

    @Override
    public Vet withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Vet(getVersion(), id).merge(this);
        }
    }

    @Override
    public Vet merge(final Vet that) {
        this.name = that.name;
        this.allSkill = new TreeSet<>(that.allSkill);
        this.allSpecies = new TreeSet<>(that.allSpecies);
        return this;
    }

    @JsonIgnore
    public Vet addAllSkill(final String... text) {
        this.allSkill.addAll(List.of(text));
        return this;
    }

    @JsonIgnore
    public Vet addAllSpecies(final String... text) {
        this.allSpecies.addAll(List.of(text));
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Vet fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Vet.class);
    }
}
