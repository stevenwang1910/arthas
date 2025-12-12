package com.taobao.arthas.lite.demo;

/**
 * Test class for Arthas Lite demo
 */
public class TestClass {
    public static void main(String[] args) throws InterruptedException {
        TestClass test = new TestClass();
        
        while (true) {
            test.executeTask();
            Thread.sleep(1000);
        }
    }

    public void executeTask() {
        long start = System.currentTimeMillis();
        
        // Simulate some work
        doWork1();
        doWork2();
        doWork3();
        
        long end = System.currentTimeMillis();
        System.out.println("Task executed in " + (end - start) + " ms");
    }

    private void doWork1() {
        // Simulate work with sleep
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void doWork2() {
        // Simulate work with loop
        for (int i = 0; i < 1000000; i++) {
            // Do some computation
            Math.sqrt(i);
        }
    }

    private void doWork3() {
        // Simulate work with method calls
        helperMethod1();
        helperMethod2();
    }

    private void helperMethod1() {
        // Simulate work
        for (int i = 0; i < 1000; i++) {
            // Do some computation
            Math.pow(i, 2);
        }
    }

    private void helperMethod2() {
        // Simulate work
        for (int i = 0; i < 1000; i++) {
            // Do some computation
            Math.pow(i, 3);
        }
    }
}
