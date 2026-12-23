package esy.backend;

import esy.api.shared.Price;
import esy.rest.JsonJpaMapper;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.dialect.HSQLDialect;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.data.mapping.context.PersistentEntities;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.core.mapping.ResourceMappings;
import org.springframework.data.rest.webmvc.json.DomainObjectReader;
import org.springframework.data.rest.webmvc.json.JsonJpaDomainObjectReader;
import org.springframework.data.rest.webmvc.mapping.Associations;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link JsonJpaDomainObjectReader} merge-patch behavior: nested embeddables
 * and simple scalar properties are applied through the setter on the entity.
 * That ensures that such a setter can emit domain events.
 */
@ExtendWith(MockitoExtension.class)
class MergePatchTest {

    private static @Nullable EntityManagerFactory entityManagerFactory;

    private static @Nullable PersistentEntities entities;

    @Mock
    private ResourceMappings mappings;

    private DomainObjectReader reader;

    private JsonMapper mapper;

    @BeforeAll
    static void createPersistentEntities() {
        final var registry = new StandardServiceRegistryBuilder()
                .applySetting(AvailableSettings.DIALECT, HSQLDialect.class.getName())
                .applySetting(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, "none")
                .build();
        final var metadata = new MetadataSources(registry)
                .addAnnotatedClass(MergePatchProbe.class)
                .addAnnotatedClass(Price.class)
                .buildMetadata();
        entityManagerFactory = metadata.buildSessionFactory();
        final var mappingContext = new JpaMetamodelMappingContext(Set.of(entityManagerFactory.getMetamodel()));
        mappingContext.afterPropertiesSet();
        entities = new PersistentEntities(Collections.singletonList(mappingContext));
    }

    @AfterAll
    static void closeEntityManagerFactory() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        final var associations = new Associations(mappings, mock(RepositoryRestConfiguration.class));
        reader = new JsonJpaDomainObjectReader(entities, associations);
        mapper = JsonJpaMapper.configure(JsonMapper.builder()).build();
    }

    @Test
    void mergePatchNestedEmbeddableWithoutIdInvokesOwnerSetter() throws Exception {
        final var original = Price.of("10.00", "EUR");
        final var probe = new MergePatchProbe().setPrice(original);
        final var before = probe.priceSetterCalls();

        final var source = new ByteArrayInputStream(
                "{\"price\":{\"value\":12.50,\"currency\":\"EUR\"}}".getBytes(StandardCharsets.UTF_8));

        final var result = reader.read(source, probe, mapper);

        assertThat(result.getPrice()).isNotSameAs(original);
        assertThat(result.getPrice().getValue()).isEqualByComparingTo(new BigDecimal("12.50"));
        assertThat(result.getPrice().getCurrency().getCurrencyCode()).isEqualTo("EUR");
        assertThat(result.priceSetterCalls()).isEqualTo(before + 1);
    }

    @Test
    void mergePatchStringPropertyApplies() throws Exception {
        final var probe = new MergePatchProbe().setName("OLD");

        final var source = new ByteArrayInputStream(
                "{\"name\":\"NEW\"}".getBytes(StandardCharsets.UTF_8));

        final var result = reader.read(source, probe, mapper);

        assertThat(result.getName()).isEqualTo("NEW");
    }

    @Test
    void mergePatchIntegerPropertyApplies() throws Exception {
        final var probe = new MergePatchProbe().setAmount(1);

        final var source = new ByteArrayInputStream(
                "{\"amount\":7}".getBytes(StandardCharsets.UTF_8));

        final var result = reader.read(source, probe, mapper);

        assertThat(result.getAmount()).isEqualTo(7);
    }
}
