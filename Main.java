package app;

import controller.*;
import model.*;
import view.MainFrame;

import javax.swing.*;

/**
 * Clase main: crea controladores, pobla catálogo y arranca la UI Swing.
 */
public class Main {
    public static void main(String[] args) {
        // Asegurar ejecución en Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            ProductController productController = new ProductController();
            CartController cartController = new CartController();
            DiscountController discountController = new DiscountController();
            
            // seed - catálogo
            productController.addProduct(new Product("P001", "Polera Basica", Category.HOMBRE, 9990));
            productController.addProduct(new Product("P002", "Jeans Skinny", Category.MUJER, 24990));
            productController.addProduct(new Product("P003", "Chaqueta Niño", Category.NINOS, 19990));
            productController.addProduct(new Product("P004", "Cinturón Cuero", Category.ACCESORIOS, 14990));
            productController.addProduct(new Product("P005", "Polera Oversize", Category.MUJER, 12990));
            productController.addProduct(new Product("P006", "Zapatos Deportivos", Category.HOMBRE, 35990));
            
            MainFrame frame = new MainFrame(productController, cartController, discountController);
            frame.setVisible(true);
        });
    }
}
