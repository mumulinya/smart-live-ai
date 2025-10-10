package com.smartLive.ai;

import java.util.Scanner;

public class IsoscelesTriangle {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("输入等腰三角形的高: ");
        int height = scanner.nextInt();
        
        System.out.println("等腰三角形效果如下:");
        
        for (int i = 1; i <= height; i++) {
            // 打印空格
            for (int j = 1; j <= height - i; j++) {
                System.out.print(" ");
            }
            // 打印星号
            for (int k = 1; k <= 2 * i - 1; k++) {
                System.out.print("*");
            }
            System.out.println();
        }
    }
}