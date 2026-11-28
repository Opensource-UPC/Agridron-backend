package pe.com.agridron.inventory.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pe.com.agridron.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;

import java.time.LocalDate;

/**
 * Row of the {@code agrochemical} table.
 */
@Entity
@Table(name = "agrochemical")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgrochemicalPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 60)
    private String type;

    @Column(nullable = false, length = 120)
    private String activeIngredient;

    @Column(nullable = false)
    private Double recommendedDoseLitersPerHa;

    @Column(nullable = false)
    private Double stockLiters;

    @Column(nullable = false)
    private Double minimumStockLiters;

    @Column(nullable = false)
    private LocalDate expirationDate;

    public AgrochemicalPersistenceEntity(String name,
                                         String type,
                                         String activeIngredient,
                                         Double recommendedDoseLitersPerHa,
                                         Double stockLiters,
                                         Double minimumStockLiters,
                                         LocalDate expirationDate) {
        update(name, type, activeIngredient, recommendedDoseLitersPerHa, stockLiters,
                minimumStockLiters, expirationDate);
    }

    /**
     * Copies the current state of the aggregate.
     */
    public void update(String name,
                       String type,
                       String activeIngredient,
                       Double recommendedDoseLitersPerHa,
                       Double stockLiters,
                       Double minimumStockLiters,
                       LocalDate expirationDate) {
        this.name = name;
        this.type = type;
        this.activeIngredient = activeIngredient;
        this.recommendedDoseLitersPerHa = recommendedDoseLitersPerHa;
        this.stockLiters = stockLiters;
        this.minimumStockLiters = minimumStockLiters;
        this.expirationDate = expirationDate;
    }
}
