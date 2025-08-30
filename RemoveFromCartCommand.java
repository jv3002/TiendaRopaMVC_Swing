package command;

import model.Cart;

public class RemoveFromCartCommand implements Command {
    private final Cart cart;
    private final String productId;

    public RemoveFromCartCommand(Cart cart, String productId) {
        this.cart = cart;
        this.productId = productId;
    }

    @Override
    public void ejecutar() {
        cart.remove(productId);
    }
}
