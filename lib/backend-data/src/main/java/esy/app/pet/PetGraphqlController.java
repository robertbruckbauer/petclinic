package esy.app.pet;

import esy.api.owner.Owner;
import esy.api.pet.Pet;
import esy.app.owner.OwnerRepository;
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
public class PetGraphqlController {

    private final PetRepository petRepository;

    private final OwnerRepository ownerRepository;

    @QueryMapping
    @Transactional(readOnly = true)
    public List<Pet> allPet() {
        return petRepository.findAll();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Pet> petById(@Argument final UUID id) {
        return petRepository.findById(id);
    }

    @BatchMapping
    @Transactional(readOnly = true)
    public Mono<Map<Pet, Owner>> owner(final List<Pet> allPet) {
        final var allOwnerId = allPet
                .stream()
                .map(p -> p.getOwner().getId())
                .collect(Collectors.toSet());
        final var ownerById = ownerRepository.findAllById(allOwnerId)
                .stream()
                .collect(Collectors.toMap(Owner::getId, o -> o));
        return Mono.just(allPet
                .stream()
                .collect(Collectors.toMap(p -> p, p -> ownerById.get(p.getOwner().getId()))));
    }

}
