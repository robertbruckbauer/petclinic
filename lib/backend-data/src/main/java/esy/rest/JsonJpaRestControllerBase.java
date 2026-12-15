package esy.rest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.rest.core.annotation.*;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public abstract class JsonJpaRestControllerBase<V extends JsonJpaEntity<V>> {

    private final ApplicationEventPublisher eventPublisher;

    private final TransactionTemplate transactionTemplate;

    @HandleBeforeCreate
    public final void beforeCreate(final V value) {
        log.info("RECEIVED [{}]; creating ...", value);
        beforeCreateTransaction(value.verify()).ifPresent(transactionTemplate::execute);
        logAccepted(value);
    }

    // tag::beforeCreateTransaction[]
    protected Optional<TransactionCallback<Void>> beforeCreateTransaction(final V value) {
        return Optional.empty();
    }
    // end::beforeCreateTransaction[]

    @HandleAfterCreate
    public final void afterCreate(final V value) {
        afterCreateTransaction(value).ifPresent(transactionTemplate::execute);
        eventPublisher.publishEvent(value);
        logCreated(value);
    }

    // tag::afterCreateTransaction[]
    protected Optional<TransactionCallback<Void>> afterCreateTransaction(final V value) {
        return Optional.empty();
    }
    // end::afterCreateTransaction[]

    @HandleBeforeSave
    public final void beforeSave(final V value) {
        log.info("RECEIVED [{}]; updating ...", value);
        beforeSaveTransaction(value.verify()).ifPresent(transactionTemplate::execute);
        logAccepted(value);
    }

    // tag::beforeSaveTransaction[]
    protected Optional<TransactionCallback<Void>> beforeSaveTransaction(final V value) {
        return Optional.empty();
    }
    // end::beforeSaveTransaction[]

    @HandleAfterSave
    public final void afterSave(final V value) {
        afterSaveTransaction(value).ifPresent(transactionTemplate::execute);
        eventPublisher.publishEvent(value);
        logUpdated(value);
    }

    // tag::afterSaveTransaction[]
    protected Optional<TransactionCallback<Void>> afterSaveTransaction(final V value) {
        return Optional.empty();
    }
    // end::afterSaveTransaction[]

    @HandleBeforeLinkSave
    public final void beforeLinkSave(final V value, final @Nullable Object rel) {
        log.info("RECEIVED [{}]; linking with [{}] ...", value, rel);
        beforeLinkSaveTransaction(value.verify(), rel).ifPresent(transactionTemplate::execute);
        logAccepted(value);
    }

    // tag::beforeLinkSaveTransaction[]
    protected Optional<TransactionCallback<Void>> beforeLinkSaveTransaction(final V value, final @Nullable Object rel) {
        return Optional.empty();
    }
    // end::beforeLinkSaveTransaction[]

    @HandleAfterLinkSave
    public final void afterLinkSave(final V value, final @Nullable Object rel) {
        afterLinkSaveTransaction(value, rel).ifPresent(transactionTemplate::execute);
        eventPublisher.publishEvent(value);
        logUpdated(value);
    }

    // tag::afterLinkSaveTransaction[]
    protected Optional<TransactionCallback<Void>> afterLinkSaveTransaction(final V value, final @Nullable Object rel) {
        return Optional.empty();
    }
    // end::afterLinkSaveTransaction[]

    @HandleBeforeDelete
    public final void beforeDelete(final V value) {
        log.info("RECEIVED [{}]; deleting ...", value);
        beforeDeleteTransaction(value.verify()).ifPresent(transactionTemplate::execute);
        logAccepted(value);
    }

    // tag::beforeDeleteTransaction[]
    protected Optional<TransactionCallback<Void>> beforeDeleteTransaction(final V value) {
        return Optional.empty();
    }
    // end::beforeDeleteTransaction[]

    @HandleAfterDelete
    public final void afterDelete(final V value) {
        afterDeleteTransaction(value).ifPresent(transactionTemplate::execute);
        eventPublisher.publishEvent(value);
        logDeleted(value);
    }

    // tag::afterDeleteTransaction[]
    protected Optional<TransactionCallback<Void>> afterDeleteTransaction(final V value) {
        return Optional.empty();
    }
    // end::afterDeleteTransaction[]

    @HandleBeforeLinkDelete
    public final void beforeLinkDelete(final V value, final @Nullable Object rel) {
        log.info("RECEIVED [{}]; unlinking [{}] ...", value, rel);
        beforeLinkDeleteTransaction(value.verify(), rel).ifPresent(transactionTemplate::execute);
        logAccepted(value);
    }

    // tag::beforeLinkDeleteTransaction[]
    protected Optional<TransactionCallback<Void>> beforeLinkDeleteTransaction(final V value, final @Nullable Object rel) {
        return Optional.empty();
    }
    // end::beforeLinkDeleteTransaction[]

    @HandleAfterLinkDelete
    public final void afterLinkDelete(final V value, final @Nullable Object rel) {
        afterLinkDeleteTransaction(value, rel).ifPresent(transactionTemplate::execute);
        eventPublisher.publishEvent(value);
        logDeleted(value);
    }

    // tag::afterLinkDeleteTransaction[]
    protected Optional<TransactionCallback<Void>> afterLinkDeleteTransaction(final V value, final @Nullable Object rel) {
        return Optional.empty();
    }
    // end::afterLinkDeleteTransaction[]

    static <T> void logAccepted(final T value) {
        log.info("ACCEPTED [{}]", value);
    }

    static <T> void logCreated(final T value) {
        log.info("CREATED [{}]", value);
    }

    static <T> void logUpdated(final T value) {
        log.info("UPDATED [{}]", value);
    }

    static <T> void logDeleted(final T value) {
        log.info("DELETED [{}]", value);
    }
}
