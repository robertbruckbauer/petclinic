package esy.backend.pick;

import esy.api.pick.Pick;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.data.rest.webmvc.BasePathAwareController;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@BasePathAwareController
@RequiredArgsConstructor
public class PickRestController {

    private final PickRepository pickRepository;

    @GetMapping("/pick/{art}")
    public ResponseEntity<CollectionModel<Pick>> findAll(@PathVariable final String art) {
        final var allPick = pickRepository.findAll(art);
        return ResponseEntity.status(HttpStatus.OK).body(CollectionModel.of(allPick));
    }

    @PostMapping("/pick/{art}")
    public ResponseEntity<Pick> createPick(@PathVariable final String art, @RequestBody final Pick body) {
        final var value = pickRepository.save(body.setArt(art).verify());
        return ResponseEntity.status(HttpStatus.CREATED).body(value);
    }

    @PutMapping("/pick/{art}/{code}")
    public ResponseEntity<Pick> updatePick(@PathVariable final String art, @PathVariable final Long code, @RequestBody final Pick body) {
        final var value = pickRepository.save(
                pickRepository.findByCode(art, code)
                        .orElseThrow(() ->
                                new DataRetrievalFailureException("Pick(" + art + ", " + code + ") not found"))
                        .setName(body.getName())
                        .setText(body.getText()));
        return ResponseEntity.status(HttpStatus.OK).body(value);
    }

    @DeleteMapping("/pick/{art}/{code}")
    public ResponseEntity<Pick> deletePick(@PathVariable("art") final String art, @PathVariable("code") final Long code) {
        final var value = pickRepository.findByCode(art, code)
                .orElseThrow(() ->
                        new DataRetrievalFailureException("Pick(" + art + ", " + code + ") not found"));
        pickRepository.delete(value);
        return ResponseEntity.status(HttpStatus.OK).body(value);
    }
}
