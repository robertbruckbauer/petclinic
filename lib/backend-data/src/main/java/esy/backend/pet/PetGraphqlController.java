package esy.backend.pet;

import esy.api.pet.Pet;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class PetGraphqlController {

    private final PetRepository petRepository;

    @QueryMapping
    @Transactional(readOnly = true)
    public long countPet() {
        return petRepository.count();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Pet> petById(@Argument final UUID id) {
        return petRepository.findById(id);
    }

}
