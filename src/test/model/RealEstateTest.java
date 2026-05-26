package test.model;

import model.RealEstate;
import model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RealEstateTest {

    private RealEstate createRealEstate() {
        RealEstate realEstate = new RealEstate();
        realEstate.setId(1);
        realEstate.setName("Apartment");
        realEstate.setInvestmentAmount(50000);
        realEstate.setCurrentValue(65000);
        realEstate.setInvestmentDate(LocalDate.now().minusYears(10));
        realEstate.setExpectedReturn(12);
        realEstate.setRiskLevel(RiskLevel.MEDIUM);

        realEstate.setLocation("Lviv");
        realEstate.setPropertyType("Apartment");

        realEstate.setMonthlyRentalIncome(400);

        realEstate.setRenovateCost(5000);
        realEstate.setRenovationIntervalYears(5);

        return realEstate;
    }

    @Test
    public void testGetLocation() {
        RealEstate realEstate = createRealEstate();

        assertEquals("Lviv", realEstate.getLocation());
    }

    @Test
    public void testGetPropertyType() {
        RealEstate realEstate = createRealEstate();

        assertEquals("Apartment", realEstate.getPropertyType());
    }

    @Test
    public void testSetLocation() {
        RealEstate realEstate = createRealEstate();

        realEstate.setLocation("Kyiv");

        assertEquals("Kyiv", realEstate.getLocation());
    }

    @Test
    public void testSetPropertyType() {
        RealEstate realEstate = createRealEstate();

        realEstate.setPropertyType("House");

        assertEquals("House", realEstate.getPropertyType());
    }

    @Test
    public void testCalculateAnnualRentalIncome() {
        RealEstate realEstate = createRealEstate();

        assertEquals(4800, realEstate.calculateAnnualRentalIncome(), 0.001);
    }

    @Test
    public void testCalculateTotalRentalIncome() {
        RealEstate realEstate = createRealEstate();

        assertEquals(48000, realEstate.calculateTotalRentalIncome(), 0.001);
    }

    @Test
    public void testCalculateTotalRenovateCost() {
        RealEstate realEstate = createRealEstate();

        assertEquals(10000, realEstate.calculateTotalRenovateCost(), 0.001);
    }

    @Test
    public void testCalculateCapitalGain() {
        RealEstate realEstate = createRealEstate();

        assertEquals(15000, realEstate.calculateCapitalGain(), 0.001);
    }

    @Test
    public void testCalculateProfit() {
        RealEstate realEstate = createRealEstate();

        assertEquals(53000, realEstate.calculateProfit(), 0.001);
    }

    @Test
    public void testGetType() {
        RealEstate realEstate = createRealEstate();

        assertEquals("RealEstate", realEstate.getType());
    }
}