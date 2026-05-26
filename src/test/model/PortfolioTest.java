package test.model;

import model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PortfolioTest {

    private Portfolio createPortfolio() {

        Portfolio portfolio = new Portfolio("Test Portfolio");

        Stock stock = new Stock();
        stock.setId(1);
        stock.setName("Apple");
        stock.setInvestmentAmount(1000);
        stock.setCurrentValue(1200);
        stock.setInvestmentDate(LocalDate.now().minusYears(3));
        stock.setRiskLevel(RiskLevel.MEDIUM);
        stock.setTicker("AAPL");
        stock.setDividendYield(5);

        Crypto crypto = new Crypto();
        crypto.setId(1);
        crypto.setName("Bitcoin");
        crypto.setInvestmentAmount(1500);
        crypto.setCurrentValue(2200);
        crypto.setInvestmentDate(LocalDate.now().minusYears(2));
        crypto.setRiskLevel(RiskLevel.HIGH);
        crypto.setBlockchain("Bitcoin");
        crypto.setVolatilityIndex(85);

        Bond bond = new Bond();
        bond.setId(1);
        bond.setName("Government Bond");
        bond.setInvestmentAmount(2000);
        bond.setCurrentValue(2000);
        bond.setInvestmentDate(LocalDate.now().minusYears(3));
        bond.setRiskLevel(RiskLevel.LOW);
        bond.setInterestRate(7);

        portfolio.addInvestment(stock);
        portfolio.addInvestment(crypto);
        portfolio.addInvestment(bond);

        return portfolio;
    }




    @Test
    public void testAddInvestment() {

        Portfolio portfolio = new Portfolio("Portfolio");

        Stock stock = new Stock();
        stock.setId(1);

        portfolio.addInvestment(stock);

        assertEquals(1, portfolio.getInvestments().size());
    }

    @Test
    public void testRemoveInvestment() {

        Portfolio portfolio = createPortfolio();

        Investment investment = portfolio.getInvestments().get(0);

        portfolio.removeInvestment(investment);

        assertEquals(2, portfolio.getInvestments().size());
    }

    @Test
    public void testCalculateTotalValue() {

        Portfolio portfolio = createPortfolio();

        assertEquals(5400,
                portfolio.calculateTotalValue(),
                0.001);
    }

    @Test
    public void testCalculateTotalProfit() {

        Portfolio portfolio = createPortfolio();

        assertEquals(1470,
                portfolio.calculateTotalProfit(),
                0.001);
    }

    @Test
    public void testSearchByRiskLevel() {

        Portfolio portfolio = createPortfolio();

        List<Investment> result =
                portfolio.searchByRiskLevel(RiskLevel.HIGH);

        assertEquals(1, result.size());

        assertEquals("Bitcoin",
                result.get(0).getName());
    }

    @Test
    public void testSearchByType() {

        Portfolio portfolio = createPortfolio();

        List<Investment> result =
                portfolio.searchByType("Stock");

        assertEquals(1, result.size());

        assertEquals("Apple",
                result.get(0).getName());
    }

    @Test
    public void testSearchByInvestmentAmountRange() {

        Portfolio portfolio = createPortfolio();

        List<Investment> result =
                portfolio.searchByInvestmentAmountRange(1000, 1600);

        assertEquals(2, result.size());
    }

    @Test
    public void testSortByProfit() {

        Portfolio portfolio = createPortfolio();

        List<Investment> sorted = portfolio.sortByProfit();

        Investment last = sorted.get(sorted.size() - 1);

        assertEquals("Bitcoin", last.getName());
    }

    @Test
    public void testCalculateTotalReturnPercentage() {
        Portfolio portfolio = createPortfolio();

        assertEquals(32.666, portfolio.calculateTotalReturnPercentage(), 0.001);
    }

    @Test
    public void testSortByReturnPercentage() {
        Portfolio portfolio = createPortfolio();

        List<Investment> sorted = portfolio.sortByReturnPercentage();

        assertEquals("Government Bond", sorted.get(0).getName());
        assertEquals("Bitcoin", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testSortByInvestmentAmount() {
        Portfolio portfolio = createPortfolio();

        List<Investment> sorted = portfolio.sortByInvestmentAmount();

        assertEquals("Apple", sorted.get(0).getName());
        assertEquals("Government Bond", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testSortByDate() {
        Portfolio portfolio = createPortfolio();

        List<Investment> sorted = portfolio.sortByDate();

        assertEquals("Apple", sorted.get(0).getName());
        assertEquals("Bitcoin", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testSortByRiskLevel() {
        Portfolio portfolio = createPortfolio();

        List<Investment> sorted = portfolio.sortByRiskLevel();

        assertEquals(RiskLevel.LOW, sorted.get(0).getRiskLevel());
        assertEquals(RiskLevel.HIGH, sorted.get(sorted.size() - 1).getRiskLevel());
    }

    @Test
    public void testSortByType() {
        Portfolio portfolio = createPortfolio();

        List<Investment> sorted = portfolio.sortByType();

        assertEquals("Bond", sorted.get(0).getType());
        assertEquals("Stock", sorted.get(sorted.size() - 1).getType());
    }

    @Test
    public void testSearchByReturnRange() {
        Portfolio portfolio = createPortfolio();

        List<Investment> result = portfolio.searchByReturnRange(20, 50);

        assertEquals(3, result.size());
        result = portfolio.searchByReturnRange(30, 50);
        assertEquals(2, result.size());
    }

    @Test
    public void testSearchByInvestmentDateRange() {
        Portfolio portfolio = createPortfolio();

        List<Investment> result = portfolio.searchByInvestmentDateRange(
                LocalDate.now().minusYears(4),
                LocalDate.now().minusYears(2)
        );

        assertEquals(3, result.size());
    }

    @Test
    public void testSearchByCurrentValueRange() {
        Portfolio portfolio = createPortfolio();

        List<Investment> result = portfolio.searchByCurrentValueRange(1000, 2100);

        assertEquals(2, result.size());
    }
}