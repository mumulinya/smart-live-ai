package com.smartLive.ai;

public class HundredChickens {
    public static void main(String[] args) {
        int count = 0;
        System.out.println("百元买百鸡的解决方案：");
        
        for (int x = 1; x <= 20; x++) { // 母鸡，最多买20只
            for (int y = 1; y <= 33; y++) { // 公鸡，最多买33只
                int z = 100 - x - y; // 小鸡数量
                
                // 检查条件：总金额为100元，且小鸡数量是3的倍数
                if (z > 0 && z % 3 == 0 && 5*x + 3*y + z/3 == 100) {
                    count++;
                    System.out.println("方案" + count + ": 母鸡" + x + "只, 公鸡" + y + "只, 小鸡" + z + "只");
                }
            }
        }
        
        System.out.println("共有 " + count + " 种买法");
    }
}