package esy.app.client;

import esy.api.client.Owner;
import esy.rest.JsonJpaRestControllerBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.data.rest.webmvc.BasePathAwareController;
import org.springframework.transaction.support.TransactionTemplate;

@RepositoryEventHandler
@BasePathAwareController
public class OwnerRestController extends JsonJpaRestControllerBase<Owner> {

    @Autowired
    public OwnerRestController(
            final ApplicationEventPublisher eventPublisher,
            final TransactionTemplate transactionTemplate) {
        super(eventPublisher, transactionTemplate);
    }
}
