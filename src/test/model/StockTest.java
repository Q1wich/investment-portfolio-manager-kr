package test.model;

import model.RiskLevel;
import model.Stock;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StockTest {

    private Stock createStock() {
        Stock stock = new Stock();
        stock.setId(1);
        stock.setName("Apple");
        stock.setInvestmentAmount(1000);
        stock.setCurrentValue(1200);
        stock.setInvestmentDate(LocalDate.now().minusYears(3));
        stock.setExpectedReturn(10);
        stock.setRiskLevel(RiskLevel.MEDIUM);
        stock.setTicker("AAPL");
        stock.setDividendYield(5);

        return stock;
    }

    @Test
    public void testGetTicker() {
        Stock stock = createStock();

        assertEquals("AAPL", stock.getTicker());
    }

    @Test
    public void testGetDividendYield() {
        Stock stock = createStock();

        assertEquals(5, stock.getDividendYield());
    }

    @Test
    public void testSetTicker() {
        Stock stock = createStock();

        stock.setTicker("TSLA");

        assertEquals("TSLA", stock.getTicker());
    }

    @Test
    public void testSetDividendYield() {
        Stock stock = createStock();

        stock.setDividendYield(8);

        assertEquals(8, stock.getDividendYield());
    }

    @Test
    public void testCalculateAnnualDividendIncome() {
        Stock stock = createStock();

        assertEquals(50, stock.calculateAnnualDividendIncome());
    }

    @Test
    public void testCalculateTotalDividendIncome() {
        Stock stock = createStock();

        assertEquals(150, stock.calculateTotalDividendIncome());
    }

    @Test
    public void testCalculateCapitalGain() {
        Stock stock = createStock();

        assertEquals(200, stock.calculateCapitalGain());
    }

    @Test
    public void testCalculateProfit() {
        Stock stock = createStock();

        assertEquals(350, stock.calculateProfit());
    }

    @Test
    public void testGetType() {
        Stock stock = createStock();

        assertEquals("Stock", stock.getType());
    }
}