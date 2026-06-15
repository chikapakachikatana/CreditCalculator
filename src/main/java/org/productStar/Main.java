package org.productStar;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double principal = readPositiveDouble(scanner, "Введите сумму кредита (руб.):");
        int years = readPositiveInt(scanner, "Введите срок кредита (в годах):");
        double annualInterestRate = readPositiveDouble(scanner, "Введите годовую процентную ставку (%):");
        double downPayment = readNonNegativeDouble(scanner, "Введите первоначальный взнос (руб., 0 если нет):");
        int paymentType = readPaymentType(scanner);

        ICalculator calculator;

        if (paymentType == 1) {
            AnnuityCalculatorWithDiscount annuityCalc = new AnnuityCalculatorWithDiscount();
            annuityCalc.setDiscount(downPayment);
            calculator = annuityCalc;
        } else {
            calculator = new DifferentiatedCalculator();
            if (downPayment > 0) {
                System.out.println("Внимание: первоначальный взнос пока поддерживается только для аннуитетного графика.");
                System.out.println("Будет выполнен расчет без учета первоначального взноса.");
            }
        }

        calculator.setPrincipal(principal);
        calculator.setAnnualInterestRate(annualInterestRate);
        calculator.setYears(years);

        calculator.calculatePayments();

        printSchedule(calculator);

        scanner.close();
    }


    private static double readPositiveDouble(Scanner scanner, String prompt) {
        double value;
        while (true) {
            System.out.println(prompt);
            if (scanner.hasNextDouble()) {
                value = scanner.nextDouble();
                if (value > 0) {
                    return value;
                } else {
                    System.out.println("Ошибка: сумма должна быть положительной. Попробуйте снова.");
                }
            } else {
                System.out.println("Ошибка: введите корректное число.");
                scanner.next();
            }
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        int value;
        while (true) {
            System.out.println(prompt);
            if (scanner.hasNextInt()) {
                value = scanner.nextInt();
                if (value > 0) {
                    return value;
                } else {
                    System.out.println("Ошибка: срок должен быть положительным. Попробуйте снова.");
                }
            } else {
                System.out.println("Ошибка: введите корректное целое число.");
                scanner.next();
            }
        }
    }

    private static double readNonNegativeDouble(Scanner scanner, String prompt) {
        double value;
        while (true) {
            System.out.println(prompt);
            if (scanner.hasNextDouble()) {
                value = scanner.nextDouble();
                if (value >= 0) {
                    return value;
                } else {
                    System.out.println("Ошибка: первоначальный взнос не может быть отрицательным.");
                }
            } else {
                System.out.println("Ошибка: введите корректное число.");
                scanner.next();
            }
        }
    }

    private static int readPaymentType(Scanner scanner) {
        int type;
        while (true) {
            System.out.println("Выберите вид платежа (1 - аннуитетный, 2 - дифференцированный):");
            if (scanner.hasNextInt()) {
                type = scanner.nextInt();
                if (type == 1 || type == 2) {
                    if (type == 2) {
                        System.out.println("Информация: дифференцированный график находится в разработке.");
                    }
                    return type;
                } else {
                    System.out.println("Ошибка: введите 1 или 2.");
                }
            } else {
                System.out.println("Ошибка: введите число 1 или 2.");
                scanner.next();
            }
        }
    }

    private static void printSchedule(ICalculator calculator) {
        System.out.println("\n=== ГРАФИК ПЛАТЕЖЕЙ ===");

        System.out.printf("Сумма кредита: %.2f руб.%n", calculator.getPrincipal());
        System.out.printf("Срок: %d лет (%d мес.)%n", calculator.getYears(), calculator.getYears() * 12);
        System.out.printf("Процентная ставка: %.2f%%%n", calculator.getAnnualInterestRate());

        if (calculator instanceof AnnuityCalculatorWithDiscount) {
            double discount = ((AnnuityCalculatorWithDiscount) calculator).getDiscount();
            if (discount > 0) {
                System.out.printf("Первоначальный взнос: %.2f руб.%n", discount);
                System.out.printf("Сумма к выдаче (тело кредита): %.2f руб.%n", calculator.getPrincipal());
            }
        }

        System.out.println("\nМесяц\tПлатеж по основному долгу\tПроцентный платеж\tОбщий платеж");
        System.out.println("--------------------------------------------------------------------------------");

        for (Payment payment : calculator.getPaymentsSchedule()) {
            System.out.printf("%d\t%.2f\t\t\t%.2f\t\t%.2f%n",
                    payment.getMonth(),
                    payment.getPrincipalPayment(),
                    payment.getInterestPayment(),
                    payment.getTotalPayment());
        }


        double overpayment = calculator.getTotalInterest();

        System.out.println("\n=== ИТОГО ===");
        System.out.printf("Общая сумма выплат: %.2f руб.%n", calculator.getTotalPayment());
        System.out.printf("Общая сумма процентов (переплата): %.2f руб.%n", overpayment);
    }
}
