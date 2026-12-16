package com.example.ebillestimator;

public class Bill {
    public long id;
    public int monthIndex;     // 0 = Jan ... 11 = Dec
    public String month;
    public int units;
    public double total;
    public double rebate;      // percent, 0 - 5
    public double finalCost;
}
