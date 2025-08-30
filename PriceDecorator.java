package discount;

public abstract class PriceDecorator implements PriceComponent {
    protected final PriceComponent wrappee;

    protected PriceDecorator(PriceComponent wrappee) {
        this.wrappee = wrappee;
    }

    @Override
    public double getPrice() { return wrappee.getPrice(); }

    @Override
    public model.Product getProduct() { return wrappee.getProduct(); }
}
