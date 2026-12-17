package esy.app.sale;

public record QuerySaleByPointOfSaleRow(
        String pointOfSale,
        int invoiceStatus,
        long saleCount,
        long totalAmount) {
}
