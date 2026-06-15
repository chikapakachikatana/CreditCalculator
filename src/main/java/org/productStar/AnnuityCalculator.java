package org.productStar;

import java.util.ArrayList;
import java.util.List;

public class AnnuityCalculator implements ICalculator {
    protected double principal;
    protected double annualInterestRate;
    protected int years;
    protected List<Payment> payments;

    @Override
    public void setPrincipal(double principal) {
        this.principal = principal;
    }

    @Override
    public double getPrincipal() {
        return principal;
    }

    @Override
    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    @Override
    public int getYears() {
        return years;
    }

    @Override
    public void setAnnualInterestRate(double annualInterestRate) {
        this.annualInterestRate = annualInterestRate;
    }

    @Override
    public void setYears(int years) {
        this.years = years;
    }

    @Override
    public void calculatePayments() {
        double monthlyRate = annualInterestRate / 12 / 100;
        int months = years * 12;

        double monthlyPayment;
        if (monthlyRate == 0) {
            monthlyPayment = principal / months;
        } else {
            double factor = Math.pow(1 + monthlyRate, months);
            monthlyPayment = principal * (monthlyRate * factor) / (factor - 1);
        }

        payments = new ArrayList<>();
        double remainingDebt = principal;

        for (int month = 1; month <= months; month++) {
            double interestPayment = remainingDebt * monthlyRate;
            double principalPayment = monthlyPayment - interestPayment;

            if (month == months) {
                principalPayment = remainingDebt;
                monthlyPayment = principalPayment + interestPayment;
            }

            remainingDebt -= principalPayment;
            payments.add(new Payment(month, principalPayment, interestPayment));
        }
    }

    @Override
    public double getTotalPayment() {
        return payments.stream().mapToDouble(Payment::getTotalPayment).sum();
    }

    @Override
    public double getTotalInterest() {
        return payments.stream().mapToDouble(Payment::getInterestPayment).sum();
    }

    @Override
    public List<Payment> getPaymentsSchedule() {
        return payments;
    }
}


