package esy.app.retail;

public record QuerySaleByPointOfSaleRow(
        String pointOfSale,
        int invoiceStatus,
        long saleCount,
        long totalAmount) {
}
