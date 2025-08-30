package model;

import java.time.LocalDateTime;
import java.util.*;

public class Order {
    private final String id;
    private final User user;
    private final List<CartItem> items;
    private final double total;
    private final LocalDateTime createdAt = LocalDateTime.now();

    public Order(String id, User user, List<CartItem> items, double total) {
        this.id = id;
        this.user = user;
        this.items = items;
        this.total = total;
    }

    public String getId() { return id; }
    public User getUser() { return user; }
    public List<CartItem> getItems() { return items; }
    public double getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
