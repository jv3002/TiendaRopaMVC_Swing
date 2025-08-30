package controller;

import model.Product;
import model.Category;

import java.util.*;

public class ProductController {
    private final List<Product> catalog = new ArrayList<>();

    public ProductController() {}

    public void addProduct(Product p) { catalog.add(p); }

    public List<Product> getCatalog() { return Collections.unmodifiableList(catalog); }

    public Optional<Product> findById(String id) {
        return catalog.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public List<Product> getByCategory(Category c) {
        List<Product> res = new ArrayList<>();
        for (Product p : catalog) if (p.getCategory() == c) res.add(p);
        return res;
    }
}
