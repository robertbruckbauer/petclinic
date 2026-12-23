package esy.backend.invoice;

import esy.dto.retail.AttachInvoiceInput;
import esy.dto.retail.AttachInvoicePayload;
import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class InvoiceGraphqlController extends JsonJpaGraphqlControllerBase {

    private final InvoiceService invoiceService;

    @MutationMapping
    @Transactional
    public AttachInvoicePayload attachInvoice(
            @Argument("saleId") final UUID saleId,
            @Argument("input") final AttachInvoiceInput input) {
        return invoiceService.attachInvoice(saleId, input);
    }
}
