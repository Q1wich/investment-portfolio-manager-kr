package model;

import java.time.LocalDate;

public class Stock extends Investment {
    private String ticker;
    private double dividendYield;
    public Stock() {

    }

    public String getTicker(){
        return ticker;
    }

    public double getDividendYield(){
        return dividendYield;
    }

    public void setTicker(String ticker){
        this.ticker = ticker;
    }

    public void setDividendYield(double dividendYield){
        this.dividendYield = dividendYield;
    }

    public double calculateAnnualDividendIncome() {
        return getInvestmentAmount() * dividendYield / 100;
    }

    public double calculateTotalDividendIncome(){
        long years = java.time.temporal.ChronoUnit.YEARS.between(getInvestmentDate(), LocalDate.now());
        return calculateAnnualDividendIncome()*years;
    }

    public double calculateCapitalGain() {
        return getCurrentValue() - getInvestmentAmount();
    }

    @Override
    public double calculateProfit(){
        return calculateCapitalGain()+calculateTotalDividendIncome();
    }

    @Override
    public String getType() {
        return "Stock";
    }


}
