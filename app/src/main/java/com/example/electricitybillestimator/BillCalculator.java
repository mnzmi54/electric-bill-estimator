package com.example.electricitybillestimator;
import java.math.BigDecimal;
import java.math.RoundingMode;
public class BillCalculator {
    public static double calculateTotalCharges(int units) {
        double total = 0;
        if (units <= 200) {
            total = units * 0.218;
        }
        else if (units <= 300) {
            total = (200 * 0.218)
                    + ((units - 200) * 0.334);
        }
        else if (units <= 600) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        }
        else {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }
        return roundMoney(total);
    }
    public static double calculateFinalCost(
            double totalCharges, double rebatePercentage) {

        double rebateAmount =
                totalCharges * (rebatePercentage / 100);

        return roundMoney(totalCharges - rebateAmount);
    }
    private static double roundMoney(double amount) {
        return BigDecimal.valueOf(amount)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
