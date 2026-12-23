package esy.backend.owner;

import esy.api.owner.Owner;
import esy.api.owner.QOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class OwnerGraphqlController {

    private final OwnerRepository ownerRepository;

    @QueryMapping
    @Transactional(readOnly = true)
    public long countOwner() {
        return ownerRepository.count();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Owner> ownerById(@Argument final UUID id) {
        return ownerRepository.findById(id);
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Owner> ownerByName(@Argument final String name) {
        final var query = QOwner.owner.name.eq(name);
        return ownerRepository.findOne(query);
    }

}
