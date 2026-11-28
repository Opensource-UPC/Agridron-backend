package pe.com.agridron.inventory.domain.model.aggregates;

import lombok.Getter;
import pe.com.agridron.inventory.domain.model.services.DomainValidation;
import pe.com.agridron.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.LocalDate;

/**
 * Agrochemical product authorized for the missions (DR-003, TU-022).
 *
 * <p>Domain aggregate without JPA annotations (see ADR-003). It keeps the stock in liters
 * and warns when it is below the minimum or already expired.</p>
 */
@Getter
public class Agrochemical extends AbstractDomainAggregateRoot<Agrochemical> {

    private static final int NAME_MAX_LENGTH = 120;
    private static final int TYPE_MAX_LENGTH = 60;
    private static final int ACTIVE_INGREDIENT_MAX_LENGTH = 120;

    private Long id;
    private String name;
    private String type;
    private String activeIngredient;
    private Double recommendedDoseLitersPerHa;
    private Double stockLiters;
    private Double minimumStockLiters;
    private LocalDate expirationDate;

    private Agrochemical() {
    }

    /**
     * Registers a new product (DR-003).
     *
     * @param today current date, used to reject an expiration date in the past
     * @throws IllegalArgumentException if some data is invalid or the product is already expired
     */
    public static Agrochemical register(String name,
                                        String type,
                                        String activeIngredient,
                                        Double recommendedDoseLitersPerHa,
                                        Double stockLiters,
                                        Double minimumStockLiters,
                                        LocalDate expirationDate,
                                        LocalDate today) {
        var agrochemical = new Agrochemical();
        agrochemical.updateDetails(
                name,
                type,
                activeIngredient,
                recommendedDoseLitersPerHa,
                stockLiters,
                minimumStockLiters,
                expirationDate,
                today);
        return agrochemical;
    }

    /**
     * Rebuilds a product that already exists in the database. It does not check the expiration
     * date, because a saved product may have expired later.
     */
    public static Agrochemical reconstitute(Long id,
                                            String name,
                                            String type,
                                            String activeIngredient,
                                            Double recommendedDoseLitersPerHa,
                                            Double stockLiters,
                                            Double minimumStockLiters,
                                            LocalDate expirationDate) {
        var agrochemical = new Agrochemical();
        agrochemical.id = DomainValidation.requirePositive(id, "id");
        agrochemical.name = DomainValidation.requireText(name, "name", NAME_MAX_LENGTH);
        agrochemical.type = DomainValidation.requireText(type, "type", TYPE_MAX_LENGTH);
        agrochemical.activeIngredient = DomainValidation.requireText(
                activeIngredient,
                "activeIngredient",
                ACTIVE_INGREDIENT_MAX_LENGTH);
        agrochemical.recommendedDoseLitersPerHa = DomainValidation.requirePositive(
                recommendedDoseLitersPerHa,
                "recommendedDoseLitersPerHa");
        agrochemical.stockLiters = DomainValidation.requireNonNegative(stockLiters, "stockLiters");
        agrochemical.minimumStockLiters = DomainValidation.requireNonNegative(
                minimumStockLiters,
                "minimumStockLiters");
        agrochemical.expirationDate = DomainValidation.requireDate(expirationDate, "expirationDate");
        return agrochemical;
    }

    /**
     * Replaces the data of the product.
     *
     * @param today current date, used to reject an expiration date in the past
     * @throws IllegalArgumentException if some data is invalid or the date is in the past
     */
    public void updateDetails(String name,
                              String type,
                              String activeIngredient,
                              Double recommendedDoseLitersPerHa,
                              Double stockLiters,
                              Double minimumStockLiters,
                              LocalDate expirationDate,
                              LocalDate today) {
        var validatedName = DomainValidation.requireText(name, "name", NAME_MAX_LENGTH);
        var validatedType = DomainValidation.requireText(type, "type", TYPE_MAX_LENGTH);
        var validatedActiveIngredient = DomainValidation.requireText(
                activeIngredient,
                "activeIngredient",
                ACTIVE_INGREDIENT_MAX_LENGTH);
        var validatedDose = DomainValidation.requirePositive(
                recommendedDoseLitersPerHa,
                "recommendedDoseLitersPerHa");
        var validatedStock = DomainValidation.requireNonNegative(stockLiters, "stockLiters");
        var validatedMinimumStock = DomainValidation.requireNonNegative(
                minimumStockLiters,
                "minimumStockLiters");
        var validatedExpirationDate = DomainValidation.requireDate(expirationDate, "expirationDate");
        if (validatedExpirationDate.isBefore(today)) {
            throw new IllegalArgumentException("expirationDate must not be in the past");
        }

        this.name = validatedName;
        this.type = validatedType;
        this.activeIngredient = validatedActiveIngredient;
        this.recommendedDoseLitersPerHa = validatedDose;
        this.stockLiters = validatedStock;
        this.minimumStockLiters = validatedMinimumStock;
        this.expirationDate = validatedExpirationDate;
    }

    /**
     * Indicates whether the stock is at or below the minimum (low stock warning of DR-003).
     */
    public boolean isLowStock() {
        return stockLiters <= minimumStockLiters;
    }

    /**
     * Indicates whether the product is already expired on the given date (expired warning of DR-003).
     */
    public boolean isExpiredOn(LocalDate date) {
        return expirationDate.isBefore(date);
    }
}
