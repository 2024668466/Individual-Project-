package com.example.ebillestimator;

import java.util.Locale;

/** Block tariff calculation (rates in RM per kWh). */
public class BillCalculator {

    public static double totalCharges(int units) {
        double total = 0;
        int remaining = units;

        int b1 = Math.min(remaining, 200);          // 1 - 200
        total += b1 * 0.218;
        remaining -= b1;

        int b2 = Math.min(remaining, 100);          // 201 - 300
        total += b2 * 0.334;
        remaining -= b2;

        int b3 = Math.min(remaining, 300);          // 301 - 600
        total += b3 * 0.516;
        remaining -= b3;

        total += remaining * 0.546;                 // 601 - 1000
        return total;
    }

    public static double finalCost(double total, double rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }

    public static String money(double v) {
        return String.format(Locale.US, "RM %.2f", v);
    }
}
