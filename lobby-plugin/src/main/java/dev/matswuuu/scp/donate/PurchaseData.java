package dev.matswuuu.scp.donate;

import ru.cristalix.core.invoice.Invoice;

public record PurchaseData<T>(String id,
                              int count,
                              Invoice invoice,
                              T data) {

    public PurchaseData(String id, int count, Invoice invoice) {
        this(id, count, invoice, null);
    }

}
