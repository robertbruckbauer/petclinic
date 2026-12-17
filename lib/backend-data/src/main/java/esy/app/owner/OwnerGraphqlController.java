package esy.app.owner;

import esy.api.owner.Owner;
import esy.api.pet.Pet;
import esy.app.pet.PetRepository;
import esy.api.owner.QOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class OwnerGraphqlController {

    private final OwnerRepository ownerRepository;

    private final PetRepository petRepository;

    @QueryMapping
    @Transactional(readOnly = true)
    public List<Owner> allOwner() {
        return ownerRepository.findAll();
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

    @BatchMapping
    @Transactional(readOnly = true)
    public Mono<Map<Owner, Set<Pet>>> allPet(final List<Owner> allOwner) {
        final var allOwnerId = allOwner
                .stream()
                .map(Owner::getId)
                .collect(Collectors.toSet());
        final var allPet = petRepository.findAllByOwnerIdIn(allOwnerId);
        final var allPetByOwner = allPet
                .stream()
                .collect(Collectors.groupingBy(Pet::getOwner, Collectors.toSet()));
        return Mono.just(allPetByOwner);
    }
}
