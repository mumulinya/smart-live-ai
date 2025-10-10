package com.smartLive.ai;

public class CoinToss {
    public static void main(String[] args) {
        int totalTosses = 1000000;
        int heads = 0;
        int tails = 0;
        
        System.out.println("模拟抛硬币 " + totalTosses + " 次:");
        
        for (int i = 0; i < totalTosses; i++) {
            // Math.random() 生成 [0,1) 的随机数
            if (Math.random() < 0.5) {
                heads++;
            } else {
                tails++;
            }
        }
        
        System.out.println("正面次数: " + heads);
        System.out.println("反面次数: " + tails);
        System.out.println("正面比例: " + (heads * 100.0 / totalTosses) + "%");
        System.out.println("反面比例: " + (tails * 100.0 / totalTosses) + "%");
    }
}