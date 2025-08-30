package command;

import service.DiscountManager;

public class ApplyPercentageDiscountCommand implements Command {
    private final double pct; // 0..1

    public ApplyPercentageDiscountCommand(double pct) {
        this.pct = pct;
    }

    @Override
    public void ejecutar() {
        DiscountManager.getInstance().addPercentageRule(pct);
    }
}
