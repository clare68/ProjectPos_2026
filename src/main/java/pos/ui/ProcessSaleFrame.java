package pos.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Paths;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import pos.domain.PaymentResult;
import pos.domain.PosException;
import pos.domain.Register;
import pos.domain.Sale;
import pos.domain.SalesLineItem;
import pos.domain.Store;
import pos.service.AuditLog;
import pos.service.InMemorySaleRepository;
import pos.service.SaleRepository;

/**
 * Swing window for the Process Sale use case: the cashier types an item ID and
 * a quantity, the running total and the line items are shown, the sale is ended
 * and a cash payment is accepted, which prints the receipt.
 *
 * <p>Like the console UI this class only calls Register system operations; all
 * business rules stay in the domain layer.</p>
 */
public class ProcessSaleFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Register register;

    private final JTextField itemField = new JTextField(12);
    private final JTextField quantityField = new JTextField("1", 4);
    private final JTextField cashField = new JTextField(10);
    private final JTextArea saleArea = new JTextArea(10, 34);
    private final JTextArea messageArea = new JTextArea(5, 34);
    private final JLabel totalLabel = new JLabel("TOTAL DUE: 0.00");

    public ProcessSaleFrame(Register register) {
        super("PoS - Process Sale");
        this.register = register;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        saleArea.setEditable(false);
        saleArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        messageArea.setEditable(false);
        messageArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        totalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(new JScrollPane(saleArea), BorderLayout.CENTER);
        add(new JScrollPane(messageArea), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Item ID:"), c);
        c.gridx = 1; panel.add(itemField, c);
        c.gridx = 2; panel.add(new JLabel("Qty:"), c);
        c.gridx = 3; panel.add(quantityField, c);

        JButton addButton = new JButton("Enter Item");
        addButton.addActionListener(e -> onEnterItem());
        c.gridx = 4; panel.add(addButton, c);

        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Cash:"), c);
        c.gridx = 1; panel.add(cashField, c);

        JButton endButton = new JButton("End Sale");
        endButton.addActionListener(e -> onEndSale());
        c.gridx = 2; panel.add(endButton, c);

        JButton payButton = new JButton("Make Payment");
        payButton.addActionListener(e -> onMakePayment());
        c.gridx = 3; panel.add(payButton, c);

        JButton newSaleButton = new JButton("New Sale");
        newSaleButton.addActionListener(e -> onNewSale());
        c.gridx = 4; panel.add(newSaleButton, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 5;
        panel.add(totalLabel, c);
        panel.setPreferredSize(new Dimension(560, 110));
        return panel;
    }

    private void onNewSale() {
        try {
            Sale sale = register.makeNewSale();
            saleArea.setText("");
            messageArea.setText("New sale started: " + sale.getId() + "\n");
            refresh(null);
        } catch (PosException ex) {
            showError(ex.getMessage());
        }
    }

    private void onEnterItem() {
        String itemID = itemField.getText().trim();
        int quantity = parseQuantity();
        if (itemID.isEmpty()) {
            showError("Enter an item ID first.");
            return;
        }
        if (quantity <= 0) {
            showError("Quantity must be a positive integer.");
            return;
        }
        try {
            register.enterItem(itemID, quantity);
            refresh(null);
            itemField.setText("");
            quantityField.setText("1");
            itemField.requestFocusInWindow();
        } catch (PosException ex) {
            showError(ex.getMessage());
        }
    }

    private void onEndSale() {
        try {
            float total = register.endSale();
            refresh(total);
            messageArea.append(String.format("Sale ended. TOTAL DUE: %.2f%n", total));
            cashField.requestFocusInWindow();
        } catch (PosException ex) {
            showError(ex.getMessage());
        }
    }

    private void onMakePayment() {
        float cash;
        try {
            cash = Float.parseFloat(cashField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Cash tendered must be a number.");
            return;
        }
        try {
            PaymentResult result = register.makePayment(cash);
            saleArea.setText(result.getReceipt());
            messageArea.append(String.format("Payment accepted. Change: %.2f%n", result.getChange()));
            totalLabel.setText("TOTAL DUE: 0.00");
            cashField.setText("");
        } catch (PosException ex) {
            showError(ex.getMessage());
        }
    }

    private int parseQuantity() {
        try {
            return Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void refresh(Float totalDue) {
        Sale sale = register.getCurrentSale();
        if (sale == null) {
            saleArea.setText("(no active sale - press New Sale)");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Sale ").append(sale.getId()).append("\n\n");
        sb.append(String.format("%-6s %-18s %4s %8s %9s%n",
                "ID", "DESCRIPTION", "QTY", "PRICE", "SUBTOTAL"));
        for (SalesLineItem line : sale.getLineItems()) {
            sb.append(String.format("%-6s %-18s %4d %8.2f %9.2f%n",
                    line.getItemID(), line.getDescription(), line.getQuantity(),
                    line.getSpec().getPrice(), line.getSubtotal()));
        }
        sb.append(String.format("%n%-38s %9.2f%n", "TOTAL", sale.getTotal()));
        saleArea.setText(sb.toString());
        totalLabel.setText(String.format("TOTAL DUE: %.2f",
                totalDue != null ? totalDue : sale.getTotal()));
    }

    private void showError(String message) {
        messageArea.append("ERROR: " + message + "\n");
    }

    public static void main(String[] args) {
        AuditLog auditLog = new AuditLog(Paths.get("audit.log"));
        SaleRepository repository = new InMemorySaleRepository();
        Store store = Store.createDefault(repository, auditLog);
        SwingUtilities.invokeLater(() -> new ProcessSaleFrame(store.getRegister()).setVisible(true));
    }
}
