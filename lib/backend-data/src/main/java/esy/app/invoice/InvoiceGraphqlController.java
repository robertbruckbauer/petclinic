package esy.app.invoice;

import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

@Controller
@RequiredArgsConstructor
public class InvoiceGraphqlController extends JsonJpaGraphqlControllerBase {

    private final InvoiceService invoiceService;

    @MutationMapping
    @Transactional
    public AttachInvoicePayload attachInvoice(@Argument("input") final AttachInvoiceInput input) {
        return invoiceService.attachInvoice(input);
    }
}
