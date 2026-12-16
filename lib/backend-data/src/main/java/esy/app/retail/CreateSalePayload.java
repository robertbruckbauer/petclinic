package esy.app.retail;

import esy.api.retail.Contact;
import esy.api.retail.Location;
import esy.api.retail.Sale;

public record CreateSalePayload(
        Sale sale,
        Contact customer,
        Location pointOfSale) {
}
