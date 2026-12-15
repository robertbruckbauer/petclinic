package esy.rest;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.AccessType;

import jakarta.persistence.*;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.springframework.data.domain.AfterDomainEventPublication;
import org.springframework.data.domain.DomainEvents;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Mapped superclass for JSON/JPA domain entities.
 * <p>
 * Declares Spring Data {@link AccessType}{@link AccessType.Type#PROPERTY PROPERTY}
 * so Spring Data REST merges through setters. When no write method exists, the merger
 * still falls back to the field.
 * <p>
 * Supports Spring Data domain events.
 */
@AccessType(AccessType.Type.PROPERTY)
@MappedSuperclass
public abstract class JsonJpaEntity<T extends JsonJpaEntity<T>> implements JsonJpaWithId<T> {

    /**
     * {@link ValidatorFactory} is thread-safe.
     */
    private static final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();

    /**
     * {@link Validator} is thread-safe.
     */
    @Transient
    @JsonIgnore
    private final transient Validator validator = validatorFactory.getValidator();

    /**
     * {@link Set} for distinct domain events
     */
    @Transient
    @JsonIgnore
    private final transient Set<Object> domainEvents = new LinkedHashSet<>();

    @Version
    @Column(name = "version", nullable = false)
    @Getter
    @JsonIgnore // -> extraJson
    private final Long version;

    @Id
    @Column(name = "id", nullable = false)
    @Getter
    @JsonProperty
    private final UUID id;

    /**
     * {@code TRUE} indicates that the data has been permanently
     * stored in a database. This means that a valid primary key
     * exists.
     */
    @Transient
    @JsonIgnore
    private boolean persisted = false;

    protected JsonJpaEntity() {
        this.version = 0L;
        this.id = UUID.randomUUID();
    }

    protected JsonJpaEntity(final Long version, final UUID id) {
        this.version = version;
        this.id = id;
    }

    /**
     * Validates the properties of this instance and throws an
     * {@link IllegalArgumentException} if anything is invalid.
     *
     * @return this instance
     */
    @SuppressWarnings("unchecked") // no other solution
    public T verify() {
        final var that = (T) this;
        final var allConstraintViolation = this.validator.validate(that);
        if (!allConstraintViolation.isEmpty()) {
            final var message = allConstraintViolation.stream()
                    .map(e -> e.getPropertyPath() + " " + e.getMessage())
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException(message);
        }
        return that;
    }

    /**
     * Registers the given domain event for publication on a call to a repository's save or delete methods.
     *
     * @param event must not be {@literal null}.
     * @return {@literal false} if this event is a duplicate
     */
    protected final boolean registerEvent(Object event) {
        return this.domainEvents.add(event);
    }

    /**
     * Clears all domain events currently held.
     */
    @AfterDomainEventPublication
    protected final void clearDomainEvents() {
        this.domainEvents.clear();
    }

    /**
     * Returns an immutable copy of all domain events currently captured.
     */
    @DomainEvents
    protected final Collection<Object> domainEvents() {
        return Collections.unmodifiableSet(domainEvents);
    }


    @Override
    public final int hashCode() {
        return Objects.hash(
                this.version,
                this.id);
    }

    @Override
    public final boolean equals(final @Nullable Object any) {
        if (this == any) {
            return true;
        }
        if (any == null) {
            return false;
        }
        if (!getClass().equals(any.getClass())) {
            return false;
        }
        @SuppressWarnings("unchecked")
        final var that = (T) any;
        return Objects.equals(this.getVersion(), that.getVersion()) &&
                Objects.equals(this.getId(), that.getId());
    }

    /**
     * Returns {@code TRUE} if all properties of this instance
     * and another instance are equal.
     * <br/>
     * Important: Do not use {@link Object#equals(Object)} and
     * {@link Object#hashCode()} here due to the use of the
     * JPA provider.
     *
     * @param that the object to compare with
     * @return {@code TRUE} or {@code FALSE}
     */
    public abstract boolean isEqual(final @Nullable T that);

    /**
     * Returns a human-readable string representation of this
     * object as a comma-separated list of some properties.
     *
     * @return comma-separated list
     */
    @Override
    public String toString() {
        return "version:" + version + ",id:" + id;
    }

    @PrePersist
    @PostLoad
    @JsonIgnore
    private void applyPersisted() {
        persisted = true;
    }

    @JsonIgnore
    public final boolean isPersisted() {
        return persisted;
    }

    @JsonIgnore
    public final boolean isNew() {
        return version == 0L;
    }

    @PreRemove
    @JsonIgnore
    private void applyUnset() {
        unset();
    }

    /**
     * Hook for delete-side domain events (e.g. relation teardown signals).
     * Defaults to no-op, subclasses override when a delete must emit events.
     */
    protected void unset() {
    }

    /**
     * Returns a human-readable string representation of this
     * object as a JSON structure of all its properties.
     *
     * @return JSON structure
     */
    public abstract String writeJson();

    /**
     * Flattens the map entries with additional properties into
     * the JSON structure.
     * <br/>
     * Important: do not use property names that conflict with
     * existing properties.
     *
     * @return JSON properties
     */
    @JsonAnyGetter
    private Map<String, Object> applyExtraJson() {
        final var allExtra = new LinkedHashMap<String, Object>();
        allExtra.put("version", getVersion());
        extraJson(allExtra);
        return allExtra;
    }

    protected void extraJson(final Map<String, Object> allExtra) {}
}
