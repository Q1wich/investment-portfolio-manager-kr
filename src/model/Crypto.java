package model;


public class Crypto extends Investment{
    private String blockchain;
    private double volatilityIndex;
    public Crypto() {

    }

    public double getVolatilityIndex(){
        return volatilityIndex;
    }

    public String getBlockchain(){
        return blockchain;
    }

    public void setBlockchain(String blockchain){
        this.blockchain = blockchain;
    }

    public void setVolatilityIndex(double volatilityIndex){
        this.volatilityIndex = volatilityIndex;
    }

    public boolean isHighVolatility() {
        return volatilityIndex >= 70;
    }

    @Override
    public double calculateProfit() {
        return getCurrentValue() - getInvestmentAmount();
    }

    @Override
    public String getType() {
        return "Crypto";
    }
}
