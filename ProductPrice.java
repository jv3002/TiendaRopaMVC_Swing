package discount;

import model.Product;

public class ProductPrice implements PriceComponent {
    private final Product product;

    public ProductPrice(Product product) {
        this.product = product;
    }

    @Override
    public double getPrice() {
        return product.getPrice();
    }

    @Override
    public Product getProduct() {
        return product;
    }
}
 