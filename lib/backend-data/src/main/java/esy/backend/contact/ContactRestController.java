package esy.backend.contact;

import esy.api.contact.Contact;
import esy.rest.JsonJpaRestControllerBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.data.rest.webmvc.BasePathAwareController;
import org.springframework.transaction.support.TransactionTemplate;

@RepositoryEventHandler
@BasePathAwareController
public class ContactRestController extends JsonJpaRestControllerBase<Contact> {

    @Autowired
    public ContactRestController(
            final ApplicationEventPublisher eventPublisher,
            final TransactionTemplate transactionTemplate) {
        super(eventPublisher, transactionTemplate);
    }
}
