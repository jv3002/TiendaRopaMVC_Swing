package view;

import controller.*;
import model.*;
import service.DiscountManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    private final ProductController productController;
    private final CartController cartController;
    private final DiscountController discountController;

    // UI components
    private final DefaultTableModel catalogModel = new DefaultTableModel(new Object[]{"ID", "Nombre", "Categoría", "Precio"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel cartModel = new DefaultTableModel(new Object[]{"ID", "Nombre", "Cant.", "Precio unit.", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTable catalogTable = new JTable(catalogModel);
    private final JTable cartTable = new JTable(cartModel);

    private final JLabel lblTotal = new JLabel("$0.00");
    private final JLabel lblStatusRules = new JLabel("No hay reglas activas");

    public MainFrame(ProductController pc, CartController cc, DiscountController dc) {
        super("Tienda Ropa - MVC + Patrones (Swing)");
        this.productController = pc;
        this.cartController = cc;
        this.discountController = dc;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(new EmptyBorder(10,10,10,10));
        add(root);

        // Top: title
        JLabel title = new JLabel("Tienda Ropa - Ejemplo MVC + Singleton + Decorator + Command", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        root.add(title, BorderLayout.NORTH);

        // Center: split pane with catalog and cart
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, productPanel(), cartPanel());
        split.setDividerLocation(520);
        root.add(split, BorderLayout.CENTER);

        // South: discounts panel
        root.add(discountPanel(), BorderLayout.SOUTH);

        refreshCatalog();
        refreshCart();
    }

    private JPanel productPanel() {
        JPanel p = new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createTitledBorder("Catálogo"));

        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(catalogTable);
        p.add(sp, BorderLayout.CENTER);

        JPanel ctr = new JPanel();
        ctr.setLayout(new FlowLayout(FlowLayout.LEFT));

        JLabel lblQty = new JLabel("Cantidad:");
        JSpinner spQty = new JSpinner(new SpinnerNumberModel(1,1,100,1));
        JButton btnAdd = new JButton("Agregar al carrito");

        btnAdd.addActionListener(e -> {
            int sel = catalogTable.getSelectedRow();
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto."); return; }
            String id = (String) catalogModel.getValueAt(sel, 0);
            productController.findById(id).ifPresent(product ->
                    cartController.addToCart(product, (Integer) spQty.getValue())
            );
            refreshCart();
        });

        ctr.add(lblQty);
        ctr.add(spQty);
        ctr.add(btnAdd);

        // Filter by category
        ctr.add(new JLabel("  Filtrar:"));
        JComboBox<String> cbCat = new JComboBox<>(new String[]{"Todos", "HOMBRE", "MUJER", "NINOS", "ACCESORIOS"});
        ctr.add(cbCat);
        JButton btnFilter = new JButton("Aplicar filtro");
        btnFilter.addActionListener(e -> {
            String sel = (String) cbCat.getSelectedItem();
            if ("Todos".equals(sel)) refreshCatalog();
            else {
                refreshCatalog(productController.getByCategory(Category.valueOf(sel)));
            }
        });
        ctr.add(btnFilter);

        p.add(ctr, BorderLayout.SOUTH);
        return p;
    }

    private JPanel cartPanel() {
        JPanel p = new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createTitledBorder("Carrito"));

        JScrollPane sp = new JScrollPane(cartTable);
        p.add(sp, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRemove = new JButton("Eliminar seleccionado");
        btnRemove.addActionListener(e -> {
            int sel = cartTable.getSelectedRow();
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Seleccione un ítem."); return; }
            String id = (String) cartModel.getValueAt(sel, 0);
            cartController.removeFromCart(id);
            refreshCart();
        });
        left.add(btnRemove);

        JButton btnClear = new JButton("Vaciar carrito");
        btnClear.addActionListener(e -> {
            cartController.clearCart();
            refreshCart();
        });
        left.add(btnClear);

        bottom.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(new JLabel("Total: "));
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        right.add(lblTotal);

        JButton btnCheckout = new JButton("Finalizar compra");
        btnCheckout.addActionListener(e -> {
            if (cartController.getCart().isEmpty()) { JOptionPane.showMessageDialog(this, "Carrito vacío."); return; }
            double total = computeTotalWithDiscount();
            // Crear orden simple (no persistente)
            String msg = String.format("Compra finalizada. Total a pagar: $%.2f", total);
            JOptionPane.showMessageDialog(this, msg);
            cartController.clearCart();
            discountController.clearRules();
            refreshCart();
            refreshRulesStatus();
        });
        right.add(btnCheckout);

        bottom.add(right, BorderLayout.EAST);

        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel discountPanel() {
        JPanel p = new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createTitledBorder("Descuentos"));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Descuento % general:"));
        JSpinner spPct = new JSpinner(new SpinnerNumberModel(10, 0, 100, 1));
        controls.add(spPct);
        JButton btnAddPct = new JButton("Agregar %");
        btnAddPct.addActionListener(e -> {
            double pct = ((Integer) spPct.getValue()).doubleValue() / 100.0;
            discountController.applyPercentage(pct);
            refreshCart();
            refreshRulesStatus();
        });
        controls.add(btnAddPct);

        controls.add(new JLabel("Descuento por categoría:"));
        JComboBox<String> cbCat = new JComboBox<>(new String[]{"HOMBRE", "MUJER", "NINOS", "ACCESORIOS"});
        controls.add(cbCat);
        JSpinner spPctCat = new JSpinner(new SpinnerNumberModel(20, 0, 100, 1));
        controls.add(spPctCat);
        JButton btnAddCat = new JButton("Agregar por categoría");
        btnAddCat.addActionListener(e -> {
            model.Category c = model.Category.valueOf((String) cbCat.getSelectedItem());
            double pct = ((Integer) spPctCat.getValue()).doubleValue() / 100.0;
            discountController.applyCategory(c, pct);
            refreshCart();
            refreshRulesStatus();
        });
        controls.add(btnAddCat);

        JButton btnClear = new JButton("Limpiar descuentos");
        btnClear.addActionListener(e -> {
            discountController.clearRules();
            refreshCart();
            refreshRulesStatus();
        });
        controls.add(btnClear);

        p.add(controls, BorderLayout.CENTER);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT));
        status.add(new JLabel("Estado: "));
        status.add(lblStatusRules);
        p.add(status, BorderLayout.SOUTH);

        return p;
    }

    private void refreshCatalog() {
        refreshCatalog(productController.getCatalog());
    }

    private void refreshCatalog(List<Product> list) {
        catalogModel.setRowCount(0);
        for (Product p : list) {
            catalogModel.addRow(new Object[]{p.getId(), p.getName(), p.getCategory().toString(), String.format("$%.2f", p.getPrice())});
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (model.CartItem it : cartController.getCart().getItems()) {
            Product p = it.getProduct();
            double discounted = discountController.getPriceWithDiscount(p);
            double subtotal = discounted * it.getQuantity();
            cartModel.addRow(new Object[]{p.getId(), p.getName(), it.getQuantity(), String.format("$%.2f", discounted), String.format("$%.2f", subtotal)});
        }
        lblTotal.setText(String.format("$%.2f", computeTotalWithDiscount()));
        refreshRulesStatus();
    }

    private double computeTotalWithDiscount() {
        double total = 0;
        for (model.CartItem it : cartController.getCart().getItems()) {
            double discounted = discountController.getPriceWithDiscount(it.getProduct());
            total += discounted * it.getQuantity();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    private void refreshRulesStatus() {
        boolean has = discountController.hasRules();
        lblStatusRules.setText(has ? "Hay descuentos activos" : "No hay reglas activas");
    }
}
