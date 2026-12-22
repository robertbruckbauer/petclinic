package esy.app.invoice;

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
            @Argument("orderId") final UUID orderId,
            @Argument("input") final AttachInvoiceInput input) {
        return invoiceService.attachInvoice(orderId, input);
    }
}
