package discount;

public class PercentageDiscountDecorator extends PriceDecorator {
    private final double percentage; // 0..1

    public PercentageDiscountDecorator(PriceComponent wrappee, double percentage) {
        super(wrappee);
        if (percentage < 0 || percentage > 1) throw new IllegalArgumentException("percentage 0..1");
        this.percentage = percentage;
    }

    @Override
    public double getPrice() {
        double base = super.getPrice();
        double res = base * (1.0 - percentage);
        return Math.round(res * 100.0) / 100.0;
    }
}
