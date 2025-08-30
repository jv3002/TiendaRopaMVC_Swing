package controller;

import command.ApplyCategoryDiscountCommand;
import command.ApplyPercentageDiscountCommand;
import model.Product;
import service.DiscountManager;

public class DiscountController {
    public void applyPercentage(double pct) {
        new ApplyPercentageDiscountCommand(pct).ejecutar();
    }

    public void applyCategory(model.Category category, double pct) {
        new ApplyCategoryDiscountCommand(category, pct).ejecutar();
    }

    public double getPriceWithDiscount(Product p) {
        return DiscountManager.getInstance().apply(p);
    }

    public void clearRules() {
        DiscountManager.getInstance().clearRules();
    }

    public boolean hasRules() {
        return DiscountManager.getInstance().hasRules();
    }
}
