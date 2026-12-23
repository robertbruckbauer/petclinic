package esy.backend.pick;

import esy.api.pick.Pick;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PickGraphqlController {

    private final PickRepository pickRepository;

    @Transactional(readOnly = true)
    @QueryMapping
    public List<Pick> allPick(@Argument final String art) {
        return pickRepository.findAll(art);
    }
}
