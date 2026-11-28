package pe.com.agridron.inventory.domain.model.aggregates;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgrochemicalTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    void registersAnAgrochemicalWithItsStock() {
        var agrochemical = Agrochemical.register(
                "Glifosato 480",
                "Herbicida",
                "Glifosato",
                2.5,
                120.0,
                20.0,
                LocalDate.of(2027, 6, 30),
                TODAY);

        assertThat(agrochemical.getId()).isNull();
        assertThat(agrochemical.getName()).isEqualTo("Glifosato 480");
        assertThat(agrochemical.isLowStock()).isFalse();
        assertThat(agrochemical.isExpiredOn(TODAY)).isFalse();
    }

    @Test
    void rejectsAnExpirationDateInThePast() {
        assertThatThrownBy(() -> Agrochemical.register(
                "Glifosato 480",
                "Herbicida",
                "Glifosato",
                2.5,
                120.0,
                20.0,
                LocalDate.of(2026, 11, 27),
                TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expirationDate");
    }

    @Test
    void rejectsAMissingActiveIngredient() {
        assertThatThrownBy(() -> Agrochemical.register(
                "Glifosato 480",
                "Herbicida",
                " ",
                2.5,
                120.0,
                20.0,
                LocalDate.of(2027, 6, 30),
                TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("activeIngredient");
    }

    @Test
    void warnsWhenTheStockIsAtTheMinimum() {
        var agrochemical = Agrochemical.reconstitute(
                1L,
                "Glifosato 480",
                "Herbicida",
                "Glifosato",
                2.5,
                20.0,
                20.0,
                LocalDate.of(2027, 6, 30));

        assertThat(agrochemical.isLowStock()).isTrue();
    }

    @Test
    void warnsWhenTheProductIsAlreadyExpired() {
        var agrochemical = Agrochemical.reconstitute(
                1L,
                "Glifosato 480",
                "Herbicida",
                "Glifosato",
                2.5,
                120.0,
                20.0,
                LocalDate.of(2026, 10, 1));

        assertThat(agrochemical.isExpiredOn(TODAY)).isTrue();
    }
}
