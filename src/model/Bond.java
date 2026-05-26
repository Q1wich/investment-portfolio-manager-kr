package model;
import java.time.LocalDate;
public class Bond extends Investment{
    private double interestRate;
    private LocalDate maturityDate;
    public Bond() {

    }

    public double getInterestRate(){
        return interestRate;
    }

    public LocalDate getMaturityDate(){
        return maturityDate;
    }

    public void setInterestRate(double interestRate){
        this.interestRate = interestRate;
    }

    public void setMaturityDate(LocalDate maturityDate){
        this.maturityDate = maturityDate;
    }

    public double calculateAnnualInterestIncome(){
        return getInvestmentAmount()*interestRate / 100;
    }

    public double calculateTotalInterestIncome() {
        long years = java.time.temporal.ChronoUnit.YEARS.between(getInvestmentDate(), LocalDate.now());
        return calculateAnnualInterestIncome() * years;
    }

    @Override
    public double calculateProfit(){
        return calculateTotalInterestIncome();
    }

    @Override
    public String getType() {
        return "Bond";
    }
}
