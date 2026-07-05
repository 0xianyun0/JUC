package com.xian.quickStart;

import java.util.concurrent.TimeUnit;

public class TestSleepAndInterrupt {
    public static void main(String[] args) throws InterruptedException {
//        System.out.println("MainThread start");
//        Thread thread = new Thread(() -> {
//            System.out.println("subThread start");
//            System.out.println("\tinterruptIdentification:" + Thread.currentThread().isInterrupted());//false
//            try {
//                System.out.println("subThread sleep");
//                TimeUnit.SECONDS.sleep(10);
//            } catch (InterruptedException e) {
//                System.out.println("subThread is Interrupted");//false
//                System.out.println("\tinterruptIdentification:" + Thread.currentThread().isInterrupted());
//            }
//            System.out.println("subThread RE_execute");
//        });
//        thread.start();
//        TimeUnit.SECONDS.sleep(2);
//        System.out.println("MainThread interrupt subThread");
//        thread.interrupt();
//        System.out.println("\tMain:interruptIdentification:" + thread.isInterrupted());//true
        normalThreadAndInterrupt();
    }

    private static void normalThreadAndInterrupt() throws InterruptedException {
        System.out.println("MainThread start");
        Thread thread = new Thread(() -> {
            System.out.println("subThread start");
            while (!Thread.currentThread().isInterrupted());//当xianch
            if (Thread.currentThread().isInterrupted())
            System.out.println("\tSub:interruptIdentification:" + Thread.currentThread().isInterrupted());

        });
        thread.start();
        TimeUnit.SECONDS.sleep(2);
        System.out.println("MainThread interrupt subThread");
        thread.interrupt();
        System.out.println("\tMain:interruptIdentification:" + thread.isInterrupted());
    }
}
