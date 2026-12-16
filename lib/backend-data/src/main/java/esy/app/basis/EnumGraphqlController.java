package esy.app.basis;

import esy.api.basis.Enum;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class EnumGraphqlController {

    private final EnumRepository enumRepository;

    @Transactional(readOnly = true)
    @QueryMapping
    public List<Enum> allEnum(@Argument final String art) {
        return enumRepository.findAll(art);
    }
}
