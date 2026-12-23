package esy.backend;

import esy.graphql.BigDecimalScalar;
import esy.graphql.CurrencyScalar;
import esy.graphql.LocalDateScalar;
import esy.graphql.LocalTimeScalar;
import esy.graphql.LongScalar;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

@Configuration
@PropertySource(
        ignoreResourceNotFound = false,
        value = "classpath:graphql.properties")
@Import({
        EndpointExceptionResolver.class,
        GraphqlExceptionResolverAdapter.class
})
public class GraphqlConfiguration {

    // tag::graphqlWiringConfigurer[]
    @Bean
    public RuntimeWiringConfigurer graphqlWiringConfigurer() {
        return builder -> builder
                .scalar(BigDecimalScalar.createScalarType())
                .scalar(CurrencyScalar.createScalarType())
                .scalar(LocalDateScalar.createScalarType())
                .scalar(LocalTimeScalar.createScalarType())
                .scalar(LongScalar.createScalarType());
    }
    // end::graphqlWiringConfigurer[]
}
