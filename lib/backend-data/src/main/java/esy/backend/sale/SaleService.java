package esy.backend.sale;

import esy.api.contact.Contact;
import esy.api.location.Location;
import esy.api.product.Product;
import esy.api.contact.QContact;
import esy.api.location.QLocation;
import esy.api.product.QProduct;
import esy.api.sale.QSale;
import esy.api.sale.Sale;
import esy.api.shared.Address;
import esy.api.shared.Price;
import esy.backend.contact.ContactRepository;
import esy.backend.location.LocationRepository;
import esy.backend.product.ProductRepository;
import esy.dto.retail.CreateSaleCustomerInput;
import esy.dto.retail.CreateSaleInput;
import esy.dto.retail.CreateSalePayload;
import esy.dto.retail.CreateSalePointOfSaleInput;
import esy.dto.retail.QuerySaleByPointOfSaleInput;
import esy.dto.retail.QuerySaleByPointOfSalePayload;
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
        final var customer = resolveCustomer(input.getCustomer());
        final var pointOfSale = resolvePointOfSale(input.getPointOfSale());
        final var sale = saleRepository.saveAndFlush(JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.externalId, input.getExternalId())
                .build()
                .setCustomer(customer)
                .setPointOfSale(pointOfSale)
                .verify());
        final var allProductInput = input.getAllProduct();
        for (var rank = 0; rank < allProductInput.size(); rank++) {
            final var productInput = allProductInput.get(rank);
            final var price = Price.of(productInput.getPrice(), Currency.getInstance("EUR"));
            productRepository.save(JsonJpaBuilder.of(Product.class)
                    .setValue(QProduct.product.rank, rank)
                    .setValue(QProduct.product.amount, productInput.getAmount())
                    .setValue(QProduct.product.externalId, productInput.getExternalId())
                    .build()
                    .setPrice(price)
                    .setPriceLocal(price)
                    .setSale(sale)
                    .verify());
        }
        return new CreateSalePayload(sale.getId(), customer.getId(), pointOfSale.getId());
    }

    private Contact resolveCustomer(final CreateSaleCustomerInput input) {
        if (input.getId() != null) {
            return contactRepository.findById(input.getId())
                    .orElseThrow(() -> new NoSuchElementException("Contact not found: " + input.getId()));
        }
        return contactRepository.saveAndFlush(JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, input.getName())
                .build()
                .setTitle(input.getTitle())
                .setAddress(Address.of(input.getAddress(), '|'))
                .verify());
    }

    private Location resolvePointOfSale(final CreateSalePointOfSaleInput input) {
        if (input.getId() != null) {
            return locationRepository.findById(input.getId())
                    .orElseThrow(() -> new NoSuchElementException("Location not found: " + input.getId()));
        }
        return locationRepository.saveAndFlush(JsonJpaBuilder.of(Location.class)
                .setValue(QLocation.location.externalId, input.getExternalId())
                .build()
                .verify());
    }
}
