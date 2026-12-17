package esy.api.pet;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import esy.api.owner.Owner;
import esy.api.owner.OwnerItem;
import esy.api.shared.Sex;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "pet", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"name","owner_id"})
})
public final class Pet extends JsonJpaEntity<Pet> {

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

    // tag::properties[]
    @NotBlank
    @Column(name = "name")
    @Getter
    @JsonProperty
    private String name;

    @NotNull
    @Column(name = "born", columnDefinition = "DATE")
    @Getter
    @JsonProperty
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DATE_PATTERN)
    private LocalDate born;

    @NotBlank
    @Column(name = "species")
    @Getter
    @JsonProperty
    private String species;

    @NotNull
    @Column(name = "sex")
    @Getter
    @JsonProperty
    @Enumerated(EnumType.STRING)
    private Sex sex;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(name = "owner_id", referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Owner owner;
    // end::properties[]

    Pet() {
        super();
        this.name = "";
        this.born = LocalDate.of(2000, 1, 1);
        this.species = "";
        this.sex = Sex.M;
        this.owner = null;
    }

    Pet(final Long version, final UUID id) {
        super(version, id);
        this.name = "";
        this.born = LocalDate.of(2000, 1, 1);
        this.species = "";
        this.sex = Sex.M;
        this.owner = null;
    }

    @Override
    public String toString() {
        return super.toString() + ",name='" + name + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Pet that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.name.equals(that.name) &&
                this.born.equals(that.born) &&
                this.species.equals(that.species) &&
                Objects.equals(this.sex, that.sex) &&
                Objects.equals(this.owner, that.owner);
    }

    @Override
    public Pet withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Pet(getVersion(), id).merge(this);
        }
    }

    @Override
    public Pet merge(final Pet that) {
        this.name = that.name;
        this.born = that.born;
        this.species = that.species;
        this.sex = that.sex;
        this.owner = that.owner;
        return this;
    }

    @Override
    protected void extraJson(final Map<String, Object> allExtra) {
        allExtra.put("ownerItem", OwnerItem.fromValue(owner));
    }

    @JsonIgnore
    public Pet setOwner(final Owner owner) {
        this.owner = owner;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Pet fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Pet.class);
    }
}
