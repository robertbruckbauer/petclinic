package esy.api.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import esy.api.sale.SaleTotalPriceEvent;
import esy.api.shared.CurrencyUnit;
import esy.api.shared.Price;
import esy.api.sale.Sale;
import esy.api.shared.PriceMin;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "product", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id"})
})
public final class Product extends JsonJpaEntity<Product> {

    // tag::properties[]
    @Column(name = "rank")
    @Getter
    @JsonProperty
    private int rank;

    @Positive
    @Column(name = "amount")
    @Getter
    @JsonProperty
    private int amount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "price_value")),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency"))
    })
    @NotNull
    @Valid
    @PriceMin("0")
    @CurrencyUnit("EUR")
    @Getter
    @JsonProperty
    private Price price;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "price_local_value")),
            @AttributeOverride(name = "currency", column = @Column(name = "price_local_currency"))
    })
    @NotNull
    @Valid
    @PriceMin(value = "0", inclusive = false)
    @Getter
    @JsonProperty
    private Price priceLocal;

    @NotBlank
    @Column(name = "external_id")
    @Getter
    @JsonProperty
    private String externalId;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(name = "sale_id", referencedColumnName = "id")
    @Getter
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private @Nullable Sale sale;
    // end::properties[]

    Product() {
        super();
        this.rank = 0;
        this.amount = 0;
        this.price = Price.of("0.00");
        this.priceLocal = Price.of("0.00");
        this.externalId = "";
        this.sale = null;
    }

    Product(final Long version, final UUID id) {
        super(version, id);
        this.rank = 0;
        this.amount = 0;
        this.price = Price.of("0.00");
        this.priceLocal = Price.of("0.00");
        this.externalId = "";
        this.sale = null;
    }

    @Override
    public String toString() {
        return super.toString() + ",rank=" + rank + ",amount=" + amount + ",externalId='" + externalId + "'";
    }

    @Override
    public boolean isEqual(final @Nullable Product that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        return this.rank == that.rank &&
                this.amount == that.amount &&
                Objects.equals(this.price, that.price) &&
                Objects.equals(this.priceLocal, that.priceLocal) &&
                this.externalId.equals(that.externalId) &&
                Objects.equals(this.sale, that.sale);
    }

    @Override
    public Product withId(final UUID id) {
        if (Objects.equals(getId(), id)) {
            return this;
        } else {
            return new Product(getVersion(), id).merge(this);
        }
    }

    @Override
    public Product merge(final Product that) {
        this.rank = that.rank;
        this.amount = that.amount;
        this.price = that.price;
        this.priceLocal = that.priceLocal;
        this.externalId = that.externalId;
        this.sale = that.sale;
        return this;
    }

    @Override
    protected void unset() {
        registerSaleTotalPriceEvent();
    }

    @JsonSetter
    public Product setRank(final int rank) {
        this.rank = rank;
        return this;
    }

    @JsonSetter
    public Product setAmount(final int amount) {
        this.amount = amount;
        registerSaleTotalPriceEvent();
        return this;
    }

    @JsonSetter
    public Product setPrice(final Price price) {
        this.price = price;
        registerSaleTotalPriceEvent();
        return this;
    }

    @JsonSetter
    public Product setPriceLocal(final Price priceLocal) {
        this.priceLocal = priceLocal;
        return this;
    }

    @JsonSetter
    public Product setSale(final Sale sale) {
        this.sale = sale;
        registerSaleTotalPriceEvent();
        return this;
    }

    private void registerSaleTotalPriceEvent() {
        if (this.sale != null) {
            registerEvent(new SaleTotalPriceEvent(this.sale.getId()));
        }
    }

    @Override
    public String writeJson() {
        return new JsonJpaMapper().writeJson(this);
    }

    public static Product fromJson(final String json) {
        return new JsonJpaMapper().parseJson(json, Product.class);
    }
}
