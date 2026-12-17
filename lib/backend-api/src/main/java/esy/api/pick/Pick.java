package esy.api.pick;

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
public final class Pick extends JsonJpaEntity<Pick> implements JsonJpaItem<String> {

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

    Pick() {
        super();
        this.art = "";
        this.code = 0L;
        this.name = "";
        this.text = "";
    }

    Pick(final Long version, final UUID id) {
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
    public boolean isEqual(final @Nullable Pick that) {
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
    public Pick withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Pick(getVersion(), id).merge(this);
        }
    }

    @Override
    public Pick merge(final Pick that) {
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
    public Pick setArt(final String art) {
        this.art = art;
        return this;
    }

    @JsonIgnore
    public Pick setCode(final Long code) {
        this.code = code;
        return this;
    }

    @JsonIgnore
    public Pick setName(final String name) {
        this.name = name;
        return this;
    }

    @JsonIgnore
    public Pick setText(final String text) {
        this.text = text;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Pick fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Pick.class);
    }
}
