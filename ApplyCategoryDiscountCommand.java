package command;

import model.Category;
import service.DiscountManager;

public class ApplyCategoryDiscountCommand implements Command {
    private final Category category;
    private final double pct; // 0..1

    public ApplyCategoryDiscountCommand(Category category, double pct) {
        this.category = category;
        this.pct = pct;
    }

    @Override
    public void ejecutar() {
        DiscountManager.getInstance().addCategoryRule(category, pct);
    }
}
