package org.productStar;

public class AnnuityCalculatorWithDiscount extends AnnuityCalculator implements IDiscount {
    private double discount;

    @Override
    public double getDiscount() {
        return discount;
    }

    @Override
    public void setDiscount(double discount) {
        this.discount = discount;
    }

    @Override
    public void setPrincipal(double principal) {
        super.setPrincipal(principal - discount);
    }

    @Override
    public double getPrincipal() {
        return super.getPrincipal();
    }

}