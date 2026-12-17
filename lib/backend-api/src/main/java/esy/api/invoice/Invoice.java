package esy.api.invoice;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import esy.api.contact.Contact;
import esy.api.sale.Sale;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "invoice", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(name = "uk_invoice", columnNames = {"sale_id"})
})
public final class Invoice extends JsonJpaEntity<Invoice> {

    // tag::properties[]
    @NotBlank
    @Column(name = "title")
    @Getter
    @JsonProperty
    private String title;

    @OneToOne(
            fetch = FetchType.LAZY,
            optional = false)
    @JoinColumn(
            name = "sale_id",
            referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Sale sale;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false)
    @JoinColumn(
            name = "recipient_id",
            referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Contact recipient;
    // end::properties[]

    Invoice() {
        super();
        this.title = "";
        this.sale = null;
        this.recipient = null;
    }

    Invoice(final Long version, final UUID id) {
        super(version, id);
        this.title = "";
        this.sale = null;
        this.recipient = null;
    }

    @Override
    public String toString() {
        return super.toString() + ",title='" + title + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Invoice that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.title.equals(that.title) &&
                Objects.equals(this.sale, that.sale) &&
                Objects.equals(this.recipient, that.recipient);
    }

    @Override
    public Invoice withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Invoice(getVersion(), id).merge(this);
        }
    }

    @Override
    public Invoice merge(final Invoice that) {
        this.title = that.title;
        this.sale = that.sale;
        this.recipient = that.recipient;
        return this;
    }

    @JsonSetter
    public Invoice setSale(final Sale sale) {
        this.sale = sale;
        return this;
    }

    /**
     * An invoice is an exclusive child of its sale and cannot be detached from it.
     */
    public Invoice removeSale() {
        throw new UnsupportedOperationException("Removing the sale from an invoice is not supported");
    }

    @JsonSetter
    public Invoice setRecipient(final Contact recipient) {
        this.recipient = recipient;
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Invoice fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Invoice.class);
    }
}
