package model;

import java.time.LocalDate;

public class RealEstate extends Investment {
    private String location;
    private String propertyType;
    private double monthlyRentalIncome;
    private double renovateCost;
    private int renovationIntervalYears;
    public RealEstate() {

    }

    public String getLocation(){
        return location;
    }

    public String getPropertyType(){
        return propertyType;
    }

    public double getMonthlyRentalIncome(){
        return monthlyRentalIncome;
    }

    public double getRenovateCost(){
        return renovateCost;
    }

    public int getRenovationIntervalYears(){
        return renovationIntervalYears;
    }

    public void setLocation(String location){
        this.location = location;
    }

    public void setPropertyType(String propertyType){
        this.propertyType = propertyType;
    }

    public void setMonthlyRentalIncome(double monthlyRentalIncome){
        this.monthlyRentalIncome = monthlyRentalIncome;
    }

    public void setRenovateCost(double renovateCost){
        this.renovateCost = renovateCost;
    }

    public void setRenovationIntervalYears(int renovationIntervalYears){
        this.renovationIntervalYears = renovationIntervalYears;
    }

    public double calculateAnnualRentalIncome(){
        return getMonthlyRentalIncome()*12;
    }

    public double calculateTotalRentalIncome(){
        long months = java.time.temporal.ChronoUnit.MONTHS.between(getInvestmentDate(), LocalDate.now());
        return getMonthlyRentalIncome() * months;
    }

    public double calculateTotalRenovateCost(){
        if (renovationIntervalYears <= 0) {
            return 0;
        }
        long years = java.time.temporal.ChronoUnit.YEARS.between(getInvestmentDate(), LocalDate.now());
        int totalRenovates = Math.toIntExact(years / renovationIntervalYears);
        return getRenovateCost()*totalRenovates;
    }

    public double calculateCapitalGain() {
        return getCurrentValue() - getInvestmentAmount();
    }

    @Override
    public double calculateProfit(){
        return calculateCapitalGain()+calculateTotalRentalIncome()-calculateTotalRenovateCost();
    }


    @Override
    public String getType() {
        return "RealEstate";
    }
}
