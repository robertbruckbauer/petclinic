package esy.backend.sale;

import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import esy.api.invoice.QInvoice;
import esy.api.location.QLocation;
import esy.api.product.QProduct;
import esy.api.sale.QSale;
import esy.dto.retail.QuerySaleByPointOfSaleInput;
import esy.dto.retail.QuerySaleByPointOfSalePayloadRow;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class QuerySaleByPointOfSaleBuilder {

    /**
     * Invoice status of a sale with an invoice.
     */
    static final int INVOICE_STATUS_INVOICED = 0;

    /**
     * Invoice status of a sale without an invoice.
     */
    static final int INVOICE_STATUS_NONE = 1;

    private final EntityManager entityManager;

    public List<QuerySaleByPointOfSalePayloadRow> fetch(final QuerySaleByPointOfSaleInput input) {
        final var invoiceStatusInput = input.getInvoiceStatus();
        final var requestedInvoiceStatus = invoiceStatusInput == null ? null : invoiceStatusInput.getValue();
        if (requestedInvoiceStatus != null
                && requestedInvoiceStatus != INVOICE_STATUS_INVOICED
                && requestedInvoiceStatus != INVOICE_STATUS_NONE) {
            return List.of();
        }
        final var sale = QSale.sale;
        final var location = QLocation.location;
        final var product = QProduct.product;
        final var invoice = QInvoice.invoice;
        final var invoiceStatus = Expressions.numberTemplate(Integer.class,
                "case when {0} is null then 1 else 0 end", invoice.id);
        final var totalNumber = sale.id.countDistinct();
        final var totalAmount = Expressions.numberTemplate(Long.class, "coalesce(sum({0}), 0L)", product.amount);
        // tag::query[]
        final var query = new JPAQueryFactory(entityManager)
                .select(location.externalId, invoiceStatus, totalNumber, totalAmount)
                .from(sale)
                .join(sale.pointOfSale, location)
                .leftJoin(sale.allProduct, product)
                .leftJoin(invoice).on(invoice.sale.eq(sale))
                .groupBy(location.externalId, invoiceStatus)
                .orderBy(location.externalId.asc(), invoiceStatus.asc());
        // end::query[]
        final var pointOfSaleExternalId = input.getPointOfSaleExternalId();
        if (pointOfSaleExternalId != null) {
            query.where(location.externalId.eq(pointOfSaleExternalId));
        }
        if (requestedInvoiceStatus != null) {
            query.where(requestedInvoiceStatus == INVOICE_STATUS_NONE ? invoice.id.isNull() : invoice.id.isNotNull());
        }
        return query.fetch().stream()
                .map(tuple -> new QuerySaleByPointOfSalePayloadRow(
                        tuple.get(location.externalId),
                        QuerySaleByPointOfSalePayloadRow.InvoiceStatusEnum.fromValue(tuple.get(invoiceStatus)),
                        tuple.get(totalNumber),
                        tuple.get(totalAmount)))
                .toList();
    }
}