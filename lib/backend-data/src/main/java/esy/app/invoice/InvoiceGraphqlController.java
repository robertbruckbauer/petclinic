package esy.app.invoice;

import esy.api.contact.Contact;
import esy.api.invoice.Invoice;
import esy.api.sale.Sale;
import esy.app.contact.ContactRepository;
import esy.app.sale.SaleRepository;
import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class InvoiceGraphqlController extends JsonJpaGraphqlControllerBase {

    private final SaleRepository saleRepository;
    private final ContactRepository contactRepository;
    private final InvoiceService invoiceService;

    @BatchMapping
    @Transactional(readOnly = true)
    public Map<Invoice, Sale> sale(final List<Invoice> allInvoice) {
        return mapManyToOne(allInvoice, Invoice::getSale, saleRepository::findAllById);
    }

    @BatchMapping
    @Transactional(readOnly = true)
    public Map<Invoice, Contact> recipient(final List<Invoice> allInvoice) {
        return mapManyToOne(allInvoice, Invoice::getRecipient, contactRepository::findAllById);
    }

    @MutationMapping
    @Transactional
    public AttachInvoicePayload attachInvoice(@Argument("input") final AttachInvoiceInput input) {
        return invoiceService.attachInvoice(input);
    }
}
