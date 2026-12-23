package esy.backend.contact;

import esy.api.contact.Contact;
import esy.api.contact.QContact;
import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Controller
@RequiredArgsConstructor
public class ContactGraphqlController extends JsonJpaGraphqlControllerBase {

    private final ContactRepository contactRepository;

    @QueryMapping
    @Transactional(readOnly = true)
    public long countContact() {
        return contactRepository.count();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Contact> contactById(@Argument("id") final UUID id) {
        return contactRepository.findById(id);
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Contact> contactByName(@Argument("name") final String name) {
        return contactRepository.findOne(QContact.contact.name.eq(name));
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public List<Contact> allContactByTitle(@Argument("title") final String title) {
        final var allContact = contactRepository.findAll(QContact.contact.title.eq(title), QContact.contact.name.asc());
        return StreamSupport.stream(allContact.spliterator(), false).toList();
    }
}
