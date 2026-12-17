package esy.app.retail;

import esy.api.office.Contact;
import esy.api.office.Location;
import esy.api.retail.Sale;

public record CreateSalePayload(
        Sale sale,
        Contact customer,
        Location pointOfSale) {
}
