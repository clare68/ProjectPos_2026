package pos.service;

import java.time.format.DateTimeFormatter;

import pos.domain.Sale;
import pos.domain.SalesLineItem;

/** Formats the customer receipt as plain text (technical service, no business logic). */
public class ReceiptPrinter {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String storeName;

    public ReceiptPrinter(String storeName) {
        this.storeName = storeName;
    }

    public String format(Sale sale, float change) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(storeName).append("\n");
        sb.append("  Receipt for sale ").append(sale.getId()).append("\n");
        sb.append("  ").append(sale.getCreatedAt().format(STAMP)).append("\n");
        sb.append("========================================\n");
        for (SalesLineItem line : sale.getLineItems()) {
            sb.append(line).append('\n');
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL%28.2f%n", sale.getTotal()));
        sb.append(String.format("CASH%29.2f%n", sale.getTendered()));
        sb.append(String.format("CHANGE%27.2f%n", change));
        sb.append("========================================\n");
        sb.append("  Thank you for shopping with us!\n");
        return sb.toString();
    }
}
