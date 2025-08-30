package controller;

import command.AddToCartCommand;
import command.RemoveFromCartCommand;
import model.Cart;
import model.Product;

public class CartController {
    private final Cart cart = new Cart();

    public Cart getCart() { return cart; }

    public void addToCart(Product p, int qty) {
        new AddToCartCommand(cart, p, qty).ejecutar();
    }

    public void removeFromCart(String productId) {
        new RemoveFromCartCommand(cart, productId).ejecutar();
    }

    public void clearCart() { cart.clear(); }
}
