package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
public class Portfolio {
    private String portfolioName;
    private List<Investment> investments;
    private static final Logger logger = LogManager.getLogger(Portfolio.class);
    public Portfolio(String portfolioName) {
        this.portfolioName = portfolioName;
        this.investments = new ArrayList<>();
    }

    public String getPortfolioName() {
        return portfolioName;
    }

    public List<Investment> getInvestments() {
        return investments;
    }

    public void setPortfolioName(String portfolioName) {
        this.portfolioName = portfolioName;
    }

    public void addInvestment(Investment investment) {
        investments.add(investment);

        logger.info("Investment added: {} ({})",
                investment.getName(),
                investment.getType());
    }

    public void removeInvestment(Investment investment) {
        investments.remove(investment);

        logger.info("Investment removed: {} ({})",
                investment.getName(),
                investment.getType());
    }

    public double calculateTotalValue() {
        double total = 0;

        for (Investment investment : investments) {
            total += investment.getCurrentValue();
        }

        return total;
    }

    public double calculateTotalProfit() {
        double total = 0;

        for (Investment investment : investments) {
            total += investment.calculateProfit();
        }

        return total;
    }

    public double calculateTotalReturnPercentage() {
        double totalInvestmentAmount = 0;

        for (Investment investment : investments) {
            totalInvestmentAmount += investment.getInvestmentAmount();
        }

        if (totalInvestmentAmount == 0) {
            return 0;
        }

        return (calculateTotalProfit() / totalInvestmentAmount) * 100;
    }

    public List<Investment> sortByProfit() {
        logger.info("Portfolio sorted by profit");

        return investments.stream().sorted(Comparator.comparingDouble(Investment::calculateProfit)).collect(Collectors.toList());
    }


    public List<Investment> sortByReturnPercentage() {
        logger.info("Portfolio sorted by return percentage");

        return investments.stream().sorted(Comparator.comparingDouble(Investment::calculateReturnPercentage)).collect(Collectors.toList());
    }

    public List<Investment> sortByInvestmentAmount() {
        logger.info("Portfolio sorted by investment amount");

        return investments.stream().sorted(Comparator.comparingDouble(Investment::getInvestmentAmount)).collect(Collectors.toList());
    }

    public List<Investment> sortByDate() {
        logger.info("Portfolio sorted by investment date");

        return investments.stream().sorted(Comparator.comparing(Investment::getInvestmentDate)).collect(Collectors.toList());
    }

    public List<Investment> sortByRiskLevel() {
        logger.info("Portfolio sorted by risk level");

        return investments.stream().sorted(Comparator.comparing(Investment::getRiskLevel)).collect(Collectors.toList());
    }

    public List<Investment> sortByType() {
        logger.info("Portfolio sorted by investment type");

        return investments.stream().sorted(Comparator.comparing(Investment::getType)).collect(Collectors.toList());
    }

    public List<Investment> searchByRiskLevel(RiskLevel riskLevel) {
        logger.info("Searching investments by risk level: {}", riskLevel);
        return investments.stream()
                .filter(investment -> investment.getRiskLevel() == riskLevel)
                .collect(Collectors.toList());
    }

    public List<Investment> searchByType(String type) {
        return investments.stream()
                .filter(investment -> investment.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    public List<Investment> searchByInvestmentAmountRange(double minAmount, double maxAmount) {
        logger.info("Searching investments by amount range: {} - {}", minAmount, maxAmount);
        return investments.stream()
                .filter(investment ->
                        investment.getInvestmentAmount() >= minAmount
                                && investment.getInvestmentAmount() <= maxAmount)
                .collect(Collectors.toList());
    }

    public List<Investment> searchByReturnRange(double minReturn, double maxReturn) {
        logger.info(
                "Searching investments by return range: {} - {}",
                minReturn,
                maxReturn
        );
        return investments.stream()
                .filter(investment -> investment.calculateReturnPercentage() >= minReturn
                        && investment.calculateReturnPercentage() <= maxReturn)
                .collect(Collectors.toList());
    }

    public List<Investment> searchByInvestmentDateRange(LocalDate startDate, LocalDate endDate) {
        logger.info(
                "Searching investments by date range: {} - {}",
                startDate,
                endDate
        );
        return investments.stream()
                .filter(investment ->
                        !investment.getInvestmentDate().isBefore(startDate)
                                && !investment.getInvestmentDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    public List<Investment> searchByCurrentValueRange(double minValue, double maxValue) {
        logger.info(
                "Searching investments by current value range: {} - {}",
                minValue,
                maxValue
        );
        return investments.stream()
                .filter(investment ->
                        investment.getCurrentValue() >= minValue
                                && investment.getCurrentValue() <= maxValue)
                .collect(Collectors.toList());
    }
}