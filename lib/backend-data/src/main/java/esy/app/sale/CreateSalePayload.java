package esy.app.sale;

import esy.api.contact.Contact;
import esy.api.location.Location;
import esy.api.sale.Sale;

public record CreateSalePayload(
        Sale sale,
        Contact customer,
        Location pointOfSale) {
}
