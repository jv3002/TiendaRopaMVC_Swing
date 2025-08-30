package model;

import java.util.*;

public class Cart {
    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public void add(Product p, int qty) {
        CartItem existing = items.get(p.getId());
        if (existing == null) items.put(p.getId(), new CartItem(p, qty));
        else existing.setQuantity(existing.getQuantity() + qty);
    }

    public void remove(String productId) { items.remove(productId); }

    public Collection<CartItem> getItems() { return items.values(); }

    public boolean isEmpty() { return items.isEmpty(); }

    public void clear() { items.clear(); }
}
