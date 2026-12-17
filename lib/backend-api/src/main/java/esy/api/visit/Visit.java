package esy.api.visit;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import esy.api.owner.OwnerItem;
import esy.api.pet.Pet;
import esy.api.pet.PetItem;
import esy.api.vet.Vet;
import esy.api.vet.VetItem;
import esy.jpa.DurationConverter;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "visit", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"date","pet_id"})
})
public final class Visit extends JsonJpaEntity<Visit> {

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

    public static final String TIME_PATTERN = "HH:mm";
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(TIME_PATTERN);

    // tag::properties[]
    @NotNull
    @Column(name = "date", columnDefinition = "DATE")
    @Getter
    @JsonProperty
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DATE_PATTERN)
    private LocalDate date;

    @Column(name = "time", columnDefinition = "TIME")
    @Getter
    @JsonProperty
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = TIME_PATTERN)
    private @Nullable LocalTime time;

    @Column(name = "text")
    @Getter
    @JsonProperty
    private String text;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = true)
    @JoinColumn(name = "pet_id", referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Pet pet;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = true)
    @JoinColumn(name = "vet_id", referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Vet vet;

    @Column(name = "billable")
    @Getter
    @JsonProperty
    private boolean billable;

    @Column(name = "duration")
    @Getter
    @JsonProperty
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Convert(converter = DurationConverter.class)
    private Duration duration;
    // end::properties[]

    Visit() {
        super();
        this.date = LocalDate.of(2000, 1, 1);
        this.time = null;
        this.text = "";
        this.pet = null;
        this.vet = null;
        this.billable = false;
        this.duration = Duration.ZERO;
    }

    Visit(final Long version, final UUID id) {
        super(version, id);
        this.date = LocalDate.of(2000, 1, 1);
        this.time = null;
        this.text = "";
        this.pet = null;
        this.vet = null;
        this.billable = false;
        this.duration = Duration.ZERO;
    }

    @Override
    public String toString() {
        return super.toString() + ",date='" + date + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Visit that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return Objects.equals(this.date, that.date) &&
                Objects.equals(this.time, that.time) &&
                Objects.equals(this.text, that.text) &&
                Objects.equals(this.pet, that.pet) &&
                Objects.equals(this.vet, that.vet) &&
                this.billable == that.billable &&
                Objects.equals(this.duration, that.duration);
    }

    @Override
    public Visit withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Visit(getVersion(), id).merge(this);
        }
    }

    @Override
    public Visit merge(final Visit that) {
        this.date = that.date;
        this.time = that.time;
        this.text = that.text;
        this.pet = that.pet;
        this.vet = that.vet;
        this.billable = that.billable;
        this.duration = that.duration;
        return this;
    }

    @Override
    protected void extraJson(final Map<String, Object> allExtra) {
        allExtra.put("ownerItem", OwnerItem.fromValue(pet));
        allExtra.put("petItem", PetItem.fromValue(pet));
        allExtra.put("vetItem", VetItem.fromValue(vet));
    }

    @JsonIgnore
    public Visit setPet(final @Nullable Pet pet) {
        this.pet = pet;
        return this;
    }

    @JsonIgnore
    public Visit setVet(final @Nullable Vet vet) {
        this.vet = vet;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Visit fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Visit.class);
    }
}
