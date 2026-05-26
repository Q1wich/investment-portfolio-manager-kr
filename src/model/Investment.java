package model;

import java.time.LocalDate;

public abstract class Investment {
    private int id;
    private String name;
    private double investmentAmount;
    private double currentValue;
    private LocalDate investmentDate;
    private double expectedReturn;
    private RiskLevel riskLevel;

    public Investment() {

    }

    public abstract double calculateProfit();

    public double calculateReturnPercentage() {
        if (investmentAmount == 0) {
            return 0;
        }
        return (calculateProfit() / investmentAmount) * 100;
    }

    public abstract String getType();

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getInvestmentAmount() {
        return investmentAmount;
    }

    public double getCurrentValue() {
        return currentValue;
    }

    public LocalDate getInvestmentDate() {
        return investmentDate;
    }

    public double getExpectedReturn() {
        return expectedReturn;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setId(int id){
        this.id = id;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setInvestmentAmount(double investmentAmount){
        this.investmentAmount = investmentAmount;
    }

    public void setInvestmentDate(LocalDate investmentDate){
        this.investmentDate = investmentDate;
    }

    public void setExpectedReturn(double expectedReturn){
        this.expectedReturn = expectedReturn;
    }

    public void setCurrentValue(double currentValue) {
        this.currentValue = currentValue;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }
}