package esy.api.sale;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.querydsl.core.annotations.PropertyType;
import com.querydsl.core.annotations.QueryType;
import esy.api.contact.Contact;
import esy.api.invoice.Invoice;
import esy.api.location.Location;
import esy.api.product.Product;
import esy.api.shared.CurrencyUnit;
import esy.api.shared.Option;
import esy.api.shared.Price;
import esy.jpa.BooleanStringConverter;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.AccessLevel;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "sale", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"}),
        @UniqueConstraint(columnNames = {"external_id"})
})
public final class Sale extends JsonJpaEntity<Sale> {

    // tag::properties[]
    @NotBlank
    @Column(name = "external_id")
    @Getter
    @JsonProperty
    private String externalId;

    @Convert(converter = BooleanStringConverter.class)
    @Column(name = "cancelled")
    @Getter
    @JsonProperty
    private boolean cancelled;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "price_total_value")),
            @AttributeOverride(name = "currency", column = @Column(name = "price_total_currency"))
    })
    @NotNull
    @Valid
    @CurrencyUnit("EUR")
    @Getter
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Price priceTotal;

    @ElementCollection(
            fetch = FetchType.EAGER)
    @CollectionTable(
            name = "sale_label",
            joinColumns = @JoinColumn(name = "id"))
    @Column(name = "label")
    @Getter
    @JsonProperty
    private SortedSet<@NotBlank String> allLabel;

    @ElementCollection(
            fetch = FetchType.EAGER)
    @CollectionTable(
            name = "sale_option",
            joinColumns = @JoinColumn(name = "id"))
    @Getter
    @JsonProperty
    private SortedSet<@Valid Option> allOption;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(name = "customer_id", referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Contact customer;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(name = "point_of_sale_id", referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Location pointOfSale;

    @OneToMany(
            fetch = FetchType.LAZY,
            mappedBy = "sale",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("rank")
    @Getter(value = AccessLevel.NONE)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Product> allProduct;

    @QueryType(PropertyType.NONE)
    @OneToOne(
            fetch = FetchType.LAZY,
            mappedBy = "sale",
            optional = true,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Invoice invoice;
    // end::properties[]

    Sale() {
        super();
        this.externalId = "";
        this.cancelled = false;
        this.priceTotal = Price.of("0.00");
        this.allLabel = new TreeSet<>();
        this.allOption = new TreeSet<>();
        this.customer = null;
        this.pointOfSale = null;
        this.allProduct = new ArrayList<>();
        this.invoice = null;
    }

    Sale(final Long version, final UUID id) {
        super(version, id);
        this.externalId = "";
        this.cancelled = false;
        this.priceTotal = Price.of("0.00");
        this.allLabel = new TreeSet<>();
        this.allOption = new TreeSet<>();
        this.customer = null;
        this.pointOfSale = null;
        this.allProduct = new ArrayList<>();
        this.invoice = null;
    }

    @Override
    public String toString() {
        return super.toString() + ",externalId='" + externalId + "',cancelled=" + cancelled;
    }

    @Override
    public boolean isEqual(final @Nullable Sale that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.externalId.equals(that.externalId) &&
                this.cancelled == that.cancelled &&
                Objects.equals(this.priceTotal, that.priceTotal) &&
                Objects.equals(this.allLabel, that.allLabel) &&
                Objects.equals(this.allOption, that.allOption) &&
                Objects.equals(this.customer, that.customer) &&
                Objects.equals(this.pointOfSale, that.pointOfSale) &&
                Objects.equals(this.invoice, that.invoice) &&
                Objects.equals(List.copyOf(this.allProduct), List.copyOf(that.allProduct));
    }

    @Override
    public Sale withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Sale(getVersion(), id).merge(this);
        }
    }

    @Override
    public Sale merge(final Sale that) {
        this.externalId = that.externalId;
        this.cancelled = that.cancelled;
        this.allLabel = new TreeSet<>(that.allLabel);
        this.allOption = new TreeSet<>(that.allOption);
        this.customer = that.customer;
        this.pointOfSale = that.pointOfSale;
        this.allProduct = new ArrayList<>(that.allProduct);
        this.invoice = that.invoice;
        return this;
    }

    /**
     * Applies the derived total of all products of this sale in EUR.
     */
    public Sale mergePriceTotal(final BigDecimal value) {
        this.priceTotal = Price.of(value, Currency.getInstance("EUR"));
        return this;
    }

    @JsonSetter
    public Sale setCustomer(final Contact customer) {
        this.customer = customer;
        return this;
    }

    @JsonSetter
    public Sale setPointOfSale(final Location pointOfSale) {
        this.pointOfSale = pointOfSale;
        return this;
    }

    @JsonSetter
    public Sale setAllProduct(final List<Product> allProduct) {
        final var allNewProduct = new ArrayList<>(allProduct);
        this.allProduct.clear();
        this.allProduct.addAll(allNewProduct);
        registerEvent(new SaleTotalPriceEvent(getId()));
        return this;
    }

    @JsonIgnore
    public Sale addLabel(final String label) {
        this.allLabel.add(label);
        return this;
    }

    @JsonIgnore
    public Sale removeLabel(final String label) {
        this.allLabel.remove(label);
        return this;
    }

    @JsonIgnore
    public Sale addOption(final Option option) {
        this.allOption.add(option);
        return this;
    }

    @JsonIgnore
    public Sale removeOption(final Option option) {
        this.allOption.remove(option);
        return this;
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Sale fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Sale.class);
    }
}
