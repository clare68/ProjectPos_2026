package pos.ui;

import java.nio.file.Paths;
import java.util.Scanner;

import pos.domain.PaymentResult;
import pos.domain.PosException;
import pos.domain.ProductSpecification;
import pos.domain.Register;
import pos.domain.Sale;
import pos.domain.SalesLineItem;
import pos.domain.Store;
import pos.service.AuditLog;
import pos.service.InMemorySaleRepository;
import pos.service.SaleRepository;

/**
 * Console user interface of the POS system (the UI layer in the logical
 * architecture). It only calls Register system operations and never contains
 * business rules itself.
 *
 * <p>Usage: {@code java pos.ui.ConsoleApp} for the interactive menu,
 * {@code java pos.ui.ConsoleApp --demo} to replay the Process Sale and
 * Handle Returns scenarios non-interactively.</p>
 */
public class ConsoleApp {

    private final Store store;
    private final Register register;
    private final AuditLog auditLog;

    public ConsoleApp(Store store, AuditLog auditLog) {
        this.store = store;
        this.register = store.getRegister();
        this.auditLog = auditLog;
    }

    public static void main(String[] args) {
        AuditLog auditLog = new AuditLog(Paths.get("audit.log"));
        SaleRepository repository = new InMemorySaleRepository();
        Store store = Store.createDefault(repository, auditLog);
        ConsoleApp app = new ConsoleApp(store, auditLog);

        boolean demo = args.length > 0 && "--demo".equals(args[0]);
        if (demo) {
            app.runDemo();
        } else {
            app.runInteractive(new Scanner(System.in));
        }
    }

    // ------------------------------------------------------------------
    // Interactive menu
    // ------------------------------------------------------------------
    public void runInteractive(Scanner in) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        Sale sale = register.makeNewSale();
                        System.out.println("New sale started: " + sale.getId());
                        break;
                    case "2":
                        enterItem(in);
                        break;
                    case "3":
                        System.out.printf("TOTAL DUE: %.2f%n", register.endSale());
                        break;
                    case "4":
                        pay(in);
                        break;
                    case "5":
                        startReturn(in);
                        break;
                    case "6":
                        enterReturnItem(in);
                        break;
                    case "7":
                        System.out.printf("REFUND: %.2f%n", register.endReturn());
                        break;
                    case "8":
                        printCatalog();
                        break;
                    case "9":
                        printStock();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Unknown option: " + choice);
                }
            } catch (PosException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
        System.out.println("Bye.");
    }

    private void printBanner() {
        System.out.println("==================================================");
        System.out.println(" " + store.getName() + " - Point of Sale System");
        System.out.println(" Register " + register.getId());
        System.out.println("==================================================");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("[1] New sale            [2] Enter item");
        System.out.println("[3] End sale            [4] Make payment");
        System.out.println("[5] Start return        [6] Enter returned item");
        System.out.println("[7] End return          [8] Show catalog");
        System.out.println("[9] Show stock          [0] Exit");
        System.out.print("> ");
    }

    private void enterItem(Scanner in) {
        System.out.print("Item ID: ");
        String itemID = in.nextLine().trim();
        System.out.print("Quantity: ");
        int qty = Integer.parseInt(in.nextLine().trim());
        register.enterItem(itemID, qty);
        Sale sale = register.getCurrentSale();
        System.out.println("Running total: " + String.format("%.2f", sale.getTotal()));
        for (SalesLineItem line : sale.getLineItems()) {
            System.out.println("  " + line);
        }
    }

    private void pay(Scanner in) {
        System.out.print("Cash tendered: ");
        float cash = Float.parseFloat(in.nextLine().trim());
        PaymentResult result = register.makePayment(cash);
        System.out.println();
        System.out.print(result.getReceipt());
        System.out.printf("CHANGE DUE: %.2f%n", result.getChange());
    }

    private void startReturn(Scanner in) {
        System.out.print("Original sale ID: ");
        String saleID = in.nextLine().trim();
        System.out.println("Return started: " + register.startReturn(saleID).getId());
    }

    private void enterReturnItem(Scanner in) {
        System.out.print("Item ID: ");
        String itemID = in.nextLine().trim();
        System.out.print("Quantity returned: ");
        int qty = Integer.parseInt(in.nextLine().trim());
        register.enterReturnItem(itemID, qty);
        System.out.printf("Refund so far: %.2f%n",
                register.getCurrentReturn().getRefundTotal());
    }

    private void printCatalog() {
        System.out.println("Catalog:");
        for (ProductSpecification spec : store.getCatalog().getAll()) {
            System.out.println("  " + spec);
        }
    }

    private void printStock() {
        System.out.println("Stock:");
        store.getInventory().snapshot()
                .forEach((id, qty) -> System.out.println("  " + id + " : " + qty));
    }

    // ------------------------------------------------------------------
    // Scripted demo: one Process Sale followed by one Handle Returns
    // ------------------------------------------------------------------
    public void runDemo() {
        printBanner();
        System.out.println();
        System.out.println("### Scenario 1 - Process Sale (main success scenario)");
        Sale sale = register.makeNewSale();
        System.out.println("1. Cashier starts a new sale -> " + sale.getId());

        register.enterItem("1001", 2);
        register.enterItem("1002", 1);
        register.enterItem("1006", 3);
        System.out.println("2. Cashier enters items (1001 x2, 1002 x1, 1006 x3):");
        for (SalesLineItem line : sale.getLineItems()) {
            System.out.println("     " + line);
        }
        System.out.printf("   Running total: %.2f%n", sale.getTotal());

        System.out.printf("3. Cashier ends the sale -> total due %.2f%n", register.endSale());
        System.out.println("4. Customer pays 100.00 in cash");
        PaymentResult result = register.makePayment(100.00f);
        System.out.println();
        System.out.print(result.getReceipt());
        System.out.printf("5. Change handed back: %.2f%n", result.getChange());
        System.out.println("   Inventory after sale: 1001=" + store.getInventory().getStock("1001")
                + " 1002=" + store.getInventory().getStock("1002")
                + " 1006=" + store.getInventory().getStock("1006"));

        System.out.println();
        System.out.println("### Extension 3a - invalid item ID");
        register.makeNewSale();
        try {
            register.enterItem("9999", 1);
        } catch (PosException e) {
            System.out.println("   System signals error -> " + e.getMessage());
        }

        System.out.println();
        System.out.println("### Scenario 2 - Handle Returns (main success scenario)");
        System.out.println("1. Customer returns 1 x 1002 against sale " + result.getSaleID());
        System.out.println("2. Cashier starts the return -> "
                + register.startReturn(result.getSaleID()).getId());
        register.enterReturnItem("1002", 1);
        System.out.println("3. Cashier records the returned item");
        System.out.printf("4. System computes the refund -> %.2f%n", register.endReturn());
        System.out.println("   Inventory after return: 1002=" + store.getInventory().getStock("1002"));

        System.out.println();
        System.out.println("### Extension 4a - item not in the original sale");
        register.startReturn(result.getSaleID());
        try {
            register.enterReturnItem("1005", 1);
        } catch (PosException e) {
            System.out.println("   System signals error -> " + e.getMessage());
        }

        System.out.println();
        System.out.println("### Audit trail (last 6 events)");
        java.util.List<String> entries = auditLog.getEntries();
        int from = Math.max(0, entries.size() - 6);
        for (String entry : entries.subList(from, entries.size())) {
            System.out.println("   " + entry);
        }
        System.out.println();
        System.out.println("Demo finished. Sales recorded: " + register.getRepository().saleCount());
    }
}
