package esy.backend;

import esy.api.shared.Price;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.annotation.AccessType;

/**
 * Minimal entity that embeds {@link Price} behind an owner setter.
 * It is registered only in the Hibernate metadata of {@link MergePatchTest}.
 */
@Entity
@Table(name = "merge_patch_probe")
@AccessType(AccessType.Type.PROPERTY)
class MergePatchProbe {

    @Id
    @Column(name = "id")
    private Long id = 1L;

    @Column(name = "name")
    private String name = "";

    @Column(name = "amount")
    private int amount;

    @Embedded
    private Price price = Price.of("0.00");

    @Transient
    private int priceSetterCalls;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MergePatchProbe setName(final String name) {
        this.name = name;
        return this;
    }

    public int getAmount() {
        return amount;
    }

    public MergePatchProbe setAmount(final int amount) {
        this.amount = amount;
        return this;
    }

    public Price getPrice() {
        return price;
    }

    public MergePatchProbe setPrice(final Price price) {
        this.price = price;
        this.priceSetterCalls++;
        return this;
    }

    int priceSetterCalls() {
        return priceSetterCalls;
    }
}
