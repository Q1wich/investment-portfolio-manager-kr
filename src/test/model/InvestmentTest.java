package test.model;

import model.Crypto;
import model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InvestmentTest {

    private Crypto createInvestment() {
        Crypto investment = new Crypto();
        investment.setId(1);
        investment.setName("Bitcoin");
        investment.setInvestmentAmount(1000);
        investment.setCurrentValue(1500);
        investment.setInvestmentDate(LocalDate.of(2022, 1, 1));
        investment.setExpectedReturn(20);
        investment.setRiskLevel(RiskLevel.HIGH);
        investment.setBlockchain("Bitcoin Blockchain");
        investment.setVolatilityIndex(80);

        return investment;
    }

    @Test
    public void testGetId() {
        Crypto investment = createInvestment();

        assertEquals(1, investment.getId());
    }

    @Test
    public void testGetName() {
        Crypto investment = createInvestment();

        assertEquals("Bitcoin", investment.getName());
    }

    @Test
    public void testGetInvestmentAmount() {
        Crypto investment = createInvestment();

        assertEquals(1000, investment.getInvestmentAmount(), 0.001);
    }

    @Test
    public void testGetCurrentValue() {
        Crypto investment = createInvestment();

        assertEquals(1500, investment.getCurrentValue(), 0.001);
    }

    @Test
    public void testGetInvestmentDate() {
        Crypto investment = createInvestment();

        assertEquals(LocalDate.of(2022, 1, 1), investment.getInvestmentDate());
    }

    @Test
    public void testGetExpectedReturn() {
        Crypto investment = createInvestment();

        assertEquals(20, investment.getExpectedReturn(), 0.001);
    }

    @Test
    public void testGetRiskLevel() {
        Crypto investment = createInvestment();

        assertEquals(RiskLevel.HIGH, investment.getRiskLevel());
    }

    @Test
    public void testCalculateProfit() {
        Crypto investment = createInvestment();

        assertEquals(500, investment.calculateProfit(), 0.001);
    }

    @Test
    public void testCalculateReturnPercentage() {
        Crypto investment = createInvestment();

        assertEquals(50, investment.calculateReturnPercentage(), 0.001);
    }

    @Test
    public void testCalculateReturnPercentageWhenInvestmentAmountIsZero() {
        Crypto investment = createInvestment();

        investment.setInvestmentAmount(0);

        assertEquals(0, investment.calculateReturnPercentage(), 0.001);
    }
}