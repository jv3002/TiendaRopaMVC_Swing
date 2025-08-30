package service;

import discount.*;
import model.Product;

import java.util.*;
import java.util.function.Function;

/**
 * Singleton DiscountManager
 * Mantiene una lista de reglas (factories) que envuelven un PriceComponent
 * con decoradores. Es accesible desde cualquier parte del sistema.
 */
public class DiscountManager {
    private static DiscountManager INSTANCE;

    // Lista de fábricas que convierten un PriceComponent en otro (decorador)
    private final List<Function<PriceComponent, PriceComponent>> rules = new ArrayList<>();

    private DiscountManager() {}

    public static synchronized DiscountManager getInstance() {
        if (INSTANCE == null) INSTANCE = new DiscountManager();
        return INSTANCE;
    }

    public void clearRules() { rules.clear(); }

    // agrega regla de porcentaje (pct en 0..1)
    public void addPercentageRule(double pct) {
        rules.add(pc -> new PercentageDiscountDecorator(pc, pct));
    }

    // agrega regla de categoría (pct en 0..1)
    public void addCategoryRule(model.Category category, double pct) {
        rules.add(pc -> new CategoryDiscountDecorator(pc, category, pct));
    }

    public boolean hasRules() { return !rules.isEmpty(); }

    /**
     * Aplica las reglas (decoradores) en orden al PriceComponent base.
     */
    public double apply(Product product) {
        PriceComponent pc = new ProductPrice(product);
        for (Function<PriceComponent, PriceComponent> f : rules) {
            pc = f.apply(pc);
        }
        return pc.getPrice();
    }
}
 