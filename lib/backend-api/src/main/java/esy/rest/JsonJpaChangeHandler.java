package esy.rest;

/**
 * Opt-in extension point for in-transaction changes triggered by persisting an aggregate root.
 * Implement as {@code {Entity}ChangeHandler} and listen to domain events with {@code @EventListener}.
 * No handler bean means the entity needs no sibling updates.
 */
public interface JsonJpaChangeHandler {
}
