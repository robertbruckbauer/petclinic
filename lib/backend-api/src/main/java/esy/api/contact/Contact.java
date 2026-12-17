package esy.api.contact;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import esy.api.shared.Address;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import esy.rest.NullOrNotBlank;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.*;

@Entity
@Table(name = "contact", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"name"})
})
public final class Contact extends JsonJpaEntity<Contact> {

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

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "address_street")),
            @AttributeOverride(name = "zip", column = @Column(name = "address_zip")),
            @AttributeOverride(name = "city", column = @Column(name = "address_city")),
            @AttributeOverride(name = "country", column = @Column(name = "address_country"))
    })
    @Valid
    @Getter
    @JsonProperty
    private @Nullable Address address;
    // end::properties[]

    Contact() {
        super();
        this.name = "";
        this.title = null;
        this.address = null;
    }

    Contact(final Long version, final UUID id) {
        super(version, id);
        this.name = "";
        this.title = null;
        this.address = null;
    }

    @Override
    public String toString() {
        return super.toString() + ",name='" + name + "',title='" + title + "',address=" + address;
    }

    @Override
    public boolean isEqual(final @Nullable Contact that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return Objects.equals(this.name, that.name)
                && Objects.equals(this.title, that.title)
                && Objects.equals(this.address, that.address);
    }

    @Override
    public Contact withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Contact(getVersion(), id).merge(this);
        }
    }

    @Override
    public Contact merge(final Contact that) {
        this.name = that.name;
        this.title = that.title;
        this.address = that.address;
        return this;
    }

    @JsonSetter
    public Contact setTitle(final @Nullable String title) {
        this.title = title;
        return this;
    }

    @JsonSetter
    public Contact setAddress(final @Nullable Address address) {
        this.address = address;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Contact fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Contact.class);
    }
}
