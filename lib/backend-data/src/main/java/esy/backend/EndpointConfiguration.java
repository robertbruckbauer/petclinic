package esy.backend;

import esy.auth.Cors;
import org.springframework.data.rest.webmvc.json.JsonJpaDomainObjectReader;
import esy.rest.JsonJpaEntity;
import esy.rest.JsonJpaMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.*;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.data.mapping.context.PersistentEntities;
import org.springframework.data.repository.support.Repositories;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.core.support.EntityLookup;
import org.springframework.data.rest.webmvc.config.PersistentEntityResourceHandlerMethodArgumentResolver;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.data.rest.webmvc.config.RootResourceInformationHandlerMethodArgumentResolver;
import org.springframework.data.rest.webmvc.json.BindContextFactory;
import org.springframework.data.rest.webmvc.json.PersistentEntitiesBindContextFactory;
import org.springframework.data.rest.webmvc.mapping.Associations;
import org.springframework.data.rest.webmvc.support.BackendIdHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.plugin.core.PluginRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.rest.core.mapping.RepositoryDetectionStrategy.RepositoryDetectionStrategies;

/**
 * @see <a href="https://spring.io/projects/spring-boot">Spring Boot project</a>
 * @see <a href="https://spring.io/projects/spring-data-rest">Spring Data REST project</a>
 * @see <a href="https://www.baeldung.com/spring-open-session-in-view">A Guide to Spring’s Opn Session in View</a>
 * @see <a href="https://stackoverflow.com/questions/44295231/how-to-set-default-value-of-exported-as-false-in-rest-resource-spring-data-rest">How to set default value of exported</a>
 * @see <a href="https://docs.spring.io/spring-data/rest/docs/current/reference/html/#getting-started.basic-settings">Basic Settings for Spring Data REST</a>
 **/
// tag::configuration[]
@Configuration
@PropertySource(
        ignoreResourceNotFound = false,
        value = "classpath:endpoint.properties")
@ComponentScan(
        basePackages = {EndpointPackageRoot.PACKAGE_NAME})
// end::configuration[]
public class EndpointConfiguration implements EndpointAware {

    /**
     * CORS configuration for all REST API requests.
     * Same values must apply to Spring Security,
     * Spring Web AND Spring Data.
     */
    void applyCorsConfiguration(final CorsRegistry registry) {
        final var registration = registry.addMapping("/**");
        Cors.withCredentials(registration::allowCredentials);
        Cors.withHeader(registration::allowedHeaders);
        Cors.withMethod(registration::allowedMethods);
        Cors.withLocalhost(registration::allowedOriginPatterns);
        Cors.withMaxAge(registration::maxAge);
        Cors.withPrivateNetwork(registration::allowPrivateNetwork);
    }

    /**
     * JSON configuration for all JPA entities.
     */
    void applyJsonConfiguration(final RepositoryRestConfiguration configuration) {
        final var provider = new ClassPathScanningCandidateComponentProvider(false);
        provider.addIncludeFilter(new AssignableTypeFilter(JsonJpaEntity.class));
        // show ID in JSON payload
        provider.findCandidateComponents(DatabaseEntityRoot.PACKAGE_PATH)
                .stream()
                .map(bean -> {
                    try {
                        return Class.forName(bean.getBeanClassName());
                    } catch (final ClassNotFoundException e) {
                        return JsonJpaEntity.class;
                    }
                })
                .forEach(configuration::exposeIdsFor);
    }

    // tag::jacksonCustomizer[]
    @Bean
    public JsonMapperBuilderCustomizer jacksonCustomizer() {
        return JsonJpaMapper::configure;
    }
    // end::jacksonCustomizer[]

    // tag::webMvcConfigurer[]
    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(final CorsRegistry registry) {
                applyCorsConfiguration(registry);
            }
        };
    }
    // end::webMvcConfigurer[]

    // tag::repositoryRestConfigurer[]
    @Bean
    public RepositoryRestConfigurer repositoryRestConfigurer() {
        return new RepositoryRestConfigurer() {

            @Override
            public void configureRepositoryRestConfiguration(final RepositoryRestConfiguration configuration, final CorsRegistry registry) {
                // apply REST defaults
                configuration.setBasePath(API_PATH);
                configuration.setRepositoryDetectionStrategy(RepositoryDetectionStrategies.ANNOTATED);
                // create JSON with content (not _embedded)
                configuration.setDefaultMediaType(MediaType.APPLICATION_JSON);
                configuration.useHalAsDefaultJsonMediaType(false);
                configuration.setReturnBodyOnCreate(true);
                configuration.setReturnBodyOnUpdate(true);
                configuration.setReturnBodyOnDelete(true);
                // expose id for value objects
                applyJsonConfiguration(configuration);
                // apply CORS settings
                applyCorsConfiguration(registry);
            }
        };
    }
    // end::repositoryRestConfigurer[]

    // tag::domainObjectReader[]
    /**
     * Drops Spring Data REST's stock {@code persistentEntityArgumentResolver} so the
     * {@link #jsonJpaPersistentEntityArgumentResolver} bean is the only candidate by type.
     */
    @Bean
    public static BeanDefinitionRegistryPostProcessor removeStockPersistentEntityArgumentResolver() {
        return new BeanDefinitionRegistryPostProcessor() {

            @Override
            public void postProcessBeanDefinitionRegistry(final BeanDefinitionRegistry registry) {
                if (registry.containsBeanDefinition("persistentEntityArgumentResolver")) {
                    registry.removeBeanDefinition("persistentEntityArgumentResolver");
                }
            }

            @Override
            public void postProcessBeanFactory(final ConfigurableListableBeanFactory beanFactory) {
                // no-op
            }
        };
    }

    /**
     * Merge-patch / JSON-patch reader that invokes owner setters for {@code @Embeddable} value objects.
     */
    @Bean
    public JsonJpaDomainObjectReader domainObjectReader(
            final PersistentEntities entities,
            final Associations associationLinks) {
        return new JsonJpaDomainObjectReader(entities, associationLinks);
    }

    /**
     * Replaces Spring Data REST's stock resolver so merge-patch and json-patch use {@link #domainObjectReader}.
     */
    @Bean
    public PersistentEntityResourceHandlerMethodArgumentResolver jsonJpaPersistentEntityArgumentResolver(
            @Qualifier("defaultMessageConverters") final List<HttpMessageConverter<?>> defaultMessageConverters,
            final RootResourceInformationHandlerMethodArgumentResolver repoRequestArgumentResolver,
            final BackendIdHandlerMethodArgumentResolver backendIdHandlerMethodArgumentResolver,
            final JsonJpaDomainObjectReader domainObjectReader,
            final PersistentEntities entities,
            final RepositoryRestConfiguration repositoryRestConfiguration,
            final Repositories repositories,
            @Qualifier("defaultConversionService") final ConversionService defaultConversionService) {
        final var allLookup = new ArrayList<EntityLookup<?>>(repositoryRestConfiguration.getEntityLookups(repositories));
        final BindContextFactory factory = new PersistentEntitiesBindContextFactory(entities, defaultConversionService);
        return new PersistentEntityResourceHandlerMethodArgumentResolver(
                defaultMessageConverters,
                repoRequestArgumentResolver,
                backendIdHandlerMethodArgumentResolver,
                domainObjectReader,
                PluginRegistry.of(allLookup),
                factory);
    }
    // end::domainObjectReader[]
}
