package esy.backend.contact;

import esy.api.contact.Contact;
import esy.api.contact.QContact;
import esy.rest.JsonJpaQueryRepository;
import esy.rest.JsonJpaRestRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "contact", collectionResourceRel = "allContact")
public interface ContactRepository extends JsonJpaRestRepository<Contact>, JsonJpaQueryRepository<Contact, QContact> {

    @Override
    default void customize(final QuerydslBindings bindings, final QContact root) {
        bindings.bind(String.class).first(this::stringEqOrLikeIgnoreCaseBinding);
    }
}
