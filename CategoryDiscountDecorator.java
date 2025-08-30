package discount;

import model.Category;

public class CategoryDiscountDecorator extends PriceDecorator {
    private final Category target;
    private final double percentage;

    public CategoryDiscountDecorator(PriceComponent wrappee, Category target, double percentage) {
        super(wrappee);
        if (percentage < 0 || percentage > 1) throw new IllegalArgumentException("percentage 0..1");
        this.target = target;
        this.percentage = percentage;
    }

    @Override
    public double getPrice() {
        double base = super.getPrice();
        if (wrappee.getProduct().getCategory() == target) {
            double res = base * (1.0 - percentage);
            return Math.round(res * 100.0) / 100.0;
        }
        return base;
    }
}
