package com.smartLive.ai;

public class TuitionDouble {
    public static void main(String[] args) {
        double tuition = 10000.0;
        double initialTuition = tuition;
        double rate = 0.07; // 7% 增长率
        int years = 0;
        
        System.out.println("初始学费: " + tuition + "元");
        System.out.println("年增长率: " + (rate * 100) + "%");
        
        while (tuition < initialTuition * 2) {
            years++;
            tuition = tuition * (1 + rate);
            System.out.println("第" + years + "年学费: " + String.format("%.2f", tuition) + "元");
        }
        
        System.out.println("\n需要 " + years + " 年学费会翻倍");
        System.out.println("最终学费: " + String.format("%.2f", tuition) + "元");
    }
}