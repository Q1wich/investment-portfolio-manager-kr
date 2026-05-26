package test.model;

import model.Bond;
import model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BondTest {

    private Bond createBond() {
        Bond bond = new Bond();
        bond.setId(1);
        bond.setName("Government Bond");
        bond.setInvestmentAmount(2000);
        bond.setCurrentValue(2000);
        bond.setInvestmentDate(LocalDate.now().minusYears(3));
        bond.setExpectedReturn(7);
        bond.setRiskLevel(RiskLevel.LOW);
        bond.setInterestRate(7);
        bond.setMaturityDate(LocalDate.now().plusYears(7));

        return bond;
    }

    @Test
    public void testGetInterestRate() {
        Bond bond = createBond();

        assertEquals(7, bond.getInterestRate(), 0.001);
    }

    @Test
    public void testGetMaturityDate() {
        Bond bond = createBond();

        assertEquals(LocalDate.now().plusYears(7), bond.getMaturityDate());
    }

    @Test
    public void testSetInterestRate() {
        Bond bond = createBond();

        bond.setInterestRate(10);

        assertEquals(10, bond.getInterestRate(), 0.001);
    }

    @Test
    public void testSetMaturityDate() {
        Bond bond = createBond();

        LocalDate newDate = LocalDate.now().plusYears(10);
        bond.setMaturityDate(newDate);

        assertEquals(newDate, bond.getMaturityDate());
    }

    @Test
    public void testCalculateAnnualInterestIncome() {
        Bond bond = createBond();

        assertEquals(140, bond.calculateAnnualInterestIncome(), 0.001);
    }

    @Test
    public void testCalculateProfit() {
        Bond bond = createBond();

        assertEquals(420, bond.calculateProfit(), 0.001);
    }

    @Test
    public void testGetType() {
        Bond bond = createBond();

        assertEquals("Bond", bond.getType());
    }
}