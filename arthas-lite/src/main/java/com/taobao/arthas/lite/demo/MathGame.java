package com.taobao.arthas.lite.demo;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 示例程序：数学游戏
 * @author lyxs
 */
public class MathGame {
    private static Random random = new Random();
    private int illegalArgumentCount = 0;
    
    public static void main(String[] args) throws InterruptedException {
        MathGame game = new MathGame();
        while (true) {
            game.run();
            TimeUnit.SECONDS.sleep(1);
        }
    }
    
    public void run() throws InterruptedException {
        try {
            int number = random.nextInt(100);
            if (number % 2 == 0) {
                number = 0 - number;
            }
            int result = primeFactors(number);
            System.out.printf("primeFactors(%d) = %d%n", number, result);
        } catch (Exception e) {
            System.out.printf("illegalArgumentCount:%d, isPrime has exception:%s%n", illegalArgumentCount, e.getMessage());
        }
    }
    
    public int primeFactors(int number) throws InterruptedException {
        if (number < 2) {
            illegalArgumentCount++;
            throw new IllegalArgumentException("number is: " + number + ", need >= 2");
        }
        
        // 模拟耗时操作
        TimeUnit.MILLISECONDS.sleep(random.nextInt(100));
        
        int result = 1;
        for (int i = 2; i <= number; i++) {
            while (number % i == 0) {
                result *= i;
                number = number / i;
            }
        }
        
        return result;
    }
    
    public boolean isPrime(int number) {
        if (number < 2) {
            return false;
        }
        for (int i = 2; i <= Math.sqrt(number); i++) {
            if (number % i == 0) {
                return false;
            }
        }
        return true;
    }
}