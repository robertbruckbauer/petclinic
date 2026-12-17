package esy.app.pet;

import com.querydsl.core.types.Predicate;
import esy.api.pet.Pet;
import esy.api.pet.PetItem;
import esy.api.pet.QPet;
import lombok.RequiredArgsConstructor;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

import static esy.EndpointAware.API_PET;

@RestController
@RequiredArgsConstructor
public class PetItemController {

    private final PetRepository petRepository;

    @GetMapping(API_PET + "/search/findAllItem")
    public ResponseEntity<CollectionModel<PetItem>> findAllItem(@QuerydslPredicate(root = Pet.class) Predicate predicate) {
        final var allItem = new ArrayList<PetItem>();
        final var orderBy = QPet.pet.name.asc();
        for (final var value : petRepository.findAll(predicate, orderBy)) {
            allItem.add(PetItem.fromValue(value));
        }
        return ResponseEntity.status(HttpStatus.OK).body(CollectionModel.of(allItem));
    }
}
