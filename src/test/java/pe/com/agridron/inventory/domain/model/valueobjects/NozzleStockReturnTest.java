package pe.com.agridron.inventory.domain.model.valueobjects;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NozzleStockReturnTest {

    @Test
    void returnsOneUnitInTheGivenState() {
        var stock = new NozzleStock(5, 1, 0);

        assertThat(stock.returnOne(NozzleUnitState.GOOD)).isEqualTo(new NozzleStock(6, 1, 0));
        assertThat(stock.returnOne(NozzleUnitState.WORN)).isEqualTo(new NozzleStock(5, 2, 0));
        assertThat(stock.returnOne(NozzleUnitState.DAMAGED)).isEqualTo(new NozzleStock(5, 1, 1));
    }
}
