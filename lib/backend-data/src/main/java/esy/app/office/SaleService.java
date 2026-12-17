package esy.app.office;

import esy.api.office.Contact;
import esy.api.office.Location;
import esy.api.retail.Product;
import esy.api.office.QContact;
import esy.api.office.QLocation;
import esy.api.retail.QProduct;
import esy.api.retail.QSale;
import esy.api.retail.Sale;
import esy.api.shared.Address;
import esy.api.shared.Price;
import esy.app.retail.CreateSaleInput;
import esy.app.retail.CreateSalePayload;
import esy.app.retail.CreateSaleCustomerInput;
import esy.app.retail.CreateSalePointOfSaleInput;
import esy.app.retail.ProductRepository;
import esy.app.retail.QuerySaleByPointOfSaleBuilder;
import esy.app.retail.QuerySaleByPointOfSaleInput;
import esy.app.retail.QuerySaleByPointOfSalePayload;
import esy.app.retail.SaleRepository;
import esy.rest.JsonJpaBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Currency;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final ContactRepository contactRepository;
    private final LocationRepository locationRepository;
    private final QuerySaleByPointOfSaleBuilder querySaleByPointOfSaleBuilder;

    public QuerySaleByPointOfSalePayload queryAllSaleByPointOfSale(final QuerySaleByPointOfSaleInput input) {
        return new QuerySaleByPointOfSalePayload(querySaleByPointOfSaleBuilder.fetch(input));
    }

    public CreateSalePayload createSale(final CreateSaleInput input) {
        final var customer = resolveCustomer(input.customer());
        final var pointOfSale = resolvePointOfSale(input.pointOfSale());
        final var sale = saleRepository.saveAndFlush(JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.externalId, input.externalId())
                .build()
                .setCustomer(customer)
                .setPointOfSale(pointOfSale)
                .verify());
        final var allProductInput = input.allProduct();
        for (var rank = 0; rank < allProductInput.size(); rank++) {
            final var productInput = allProductInput.get(rank);
            final var price = Price.of(productInput.price(), Currency.getInstance("EUR"));
            productRepository.save(JsonJpaBuilder.of(Product.class)
                    .setValue(QProduct.product.rank, rank)
                    .setValue(QProduct.product.amount, productInput.amount())
                    .setValue(QProduct.product.externalId, productInput.externalId())
                    .build()
                    .setPrice(price)
                    .setPriceLocal(price)
                    .setSale(sale)
                    .verify());
        }
        return new CreateSalePayload(sale, customer, pointOfSale);
    }

    private Contact resolveCustomer(final CreateSaleCustomerInput input) {
        if (input.id() != null) {
            return contactRepository.findById(input.id())
                    .orElseThrow(() -> new NoSuchElementException("Contact not found: " + input.id()));
        }
        return contactRepository.saveAndFlush(JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, input.name())
                .build()
                .setTitle(input.title())
                .setAddress(Address.of(input.address(), '|'))
                .verify());
    }

    private Location resolvePointOfSale(final CreateSalePointOfSaleInput input) {
        if (input.id() != null) {
            return locationRepository.findById(input.id())
                    .orElseThrow(() -> new NoSuchElementException("Location not found: " + input.id()));
        }
        return locationRepository.saveAndFlush(JsonJpaBuilder.of(Location.class)
                .setValue(QLocation.location.externalId, input.externalId())
                .build()
                .verify());
    }
}
