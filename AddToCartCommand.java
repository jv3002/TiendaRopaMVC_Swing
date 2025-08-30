package command;

import model.Cart;
import model.Product;

public class AddToCartCommand implements Command {
    private final Cart cart;
    private final Product product;
    private final int qty;

    public AddToCartCommand(Cart cart, Product product, int qty) {
        this.cart = cart;
        this.product = product;
        this.qty = qty;
    }

    @Override
    public void ejecutar() {
        cart.add(product, qty);
    }
}
