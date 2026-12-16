package esy.app.retail;

import esy.api.retail.Invoice;
import esy.api.retail.QInvoice;
import esy.rest.JsonJpaQueryRepository;
import esy.rest.JsonJpaRestRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "invoice", collectionResourceRel = "allInvoice")
public interface InvoiceRepository extends JsonJpaRestRepository<Invoice>, JsonJpaQueryRepository<Invoice, QInvoice> {

    @Override
    default void customize(final QuerydslBindings bindings, final QInvoice root) {
        bindings.bind(String.class).first(this::stringEqOrLikeIgnoreCaseBinding);
    }
}
