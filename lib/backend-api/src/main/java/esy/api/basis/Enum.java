package esy.api.basis;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaItem;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "enum", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"art", "code"}),
        @UniqueConstraint(columnNames = {"art", "name"})
})
public final class Enum extends JsonJpaEntity<Enum> implements JsonJpaItem<String> {

    // tag::properties[]
    @NotBlank
    @Column(name = "art")
    @Getter
    @JsonProperty
    private String art;

    @PositiveOrZero
    @Column(name = "code")
    @Getter
    @JsonProperty
    private Long code;

    @NotBlank
    @Column(name = "name")
    @Getter
    @JsonProperty
    private String name;

    @NotBlank
    @Column(name = "text")
    @Getter
    @JsonProperty
    private String text;
    // end::properties[]

    Enum() {
        super();
        this.art = "";
        this.code = 0L;
        this.name = "";
        this.text = "";
    }

    Enum(final Long version, final UUID id) {
        super(version, id);
        this.art = "";
        this.code = 0L;
        this.name = "";
        this.text = "";
    }

    @Override
    public String toString() {
        return super.toString() + ",art='" + art + "'" + ",text='" + text + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Enum that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.art.equals(that.art) &&
                this.code.equals(that.code) &&
                this.name.equals(that.name) &&
                this.text.equals(that.text);
    }

    @Override
    public Enum withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Enum(getVersion(), id).merge(this);
        }
    }

    @Override
    public Enum merge(final Enum that) {
        this.art = that.art;
        this.code = that.code;
        this.name = that.name;
        this.text = that.text;
        return this;
    }

    @Override
    @JsonProperty
    public String getValue() {
        return name;
    }

    @JsonIgnore
    public Enum setArt(final String art) {
        this.art = art;
        return this;
    }

    @JsonIgnore
    public Enum setCode(final Long code) {
        this.code = code;
        return this;
    }

    @JsonIgnore
    public Enum setName(final String name) {
        this.name = name;
        return this;
    }

    @JsonIgnore
    public Enum setText(final String text) {
        this.text = text;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Enum fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Enum.class);
    }
}
