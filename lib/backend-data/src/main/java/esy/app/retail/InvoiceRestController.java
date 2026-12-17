package esy.app.retail;

import esy.api.retail.Invoice;
import esy.app.office.InvoiceService;
import esy.rest.JsonJpaRestControllerBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.data.rest.webmvc.BasePathAwareController;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;

@RepositoryEventHandler
@BasePathAwareController
public class InvoiceRestController extends JsonJpaRestControllerBase<Invoice> {

    private final InvoiceService invoiceService;

    @Autowired
    public InvoiceRestController(
            final ApplicationEventPublisher eventPublisher,
            final TransactionTemplate transactionTemplate,
            final InvoiceService invoiceService) {
        super(eventPublisher, transactionTemplate);
        this.invoiceService = invoiceService;
    }

    @Override
    protected Optional<TransactionCallback<Void>> beforeCreateTransaction(final Invoice value) {
        return Optional.of(status -> {
            invoiceService.verifySaleHasNoOtherInvoice(value);
            return null;
        });
    }

    @Override
    protected Optional<TransactionCallback<Void>> beforeSaveTransaction(final Invoice value) {
        return Optional.of(status -> {
            invoiceService.verifySaleHasNoOtherInvoice(value);
            return null;
        });
    }
}