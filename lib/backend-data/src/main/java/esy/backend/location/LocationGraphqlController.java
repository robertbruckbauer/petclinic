package esy.backend.location;

import esy.api.location.Location;
import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class LocationGraphqlController extends JsonJpaGraphqlControllerBase {

    private final LocationRepository locationRepository;

    @QueryMapping
    @Transactional(readOnly = true)
    public long countLocation() {
        return locationRepository.count();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Location> locationById(@Argument("id") final UUID id) {
        return locationRepository.findById(id);
    }
}
