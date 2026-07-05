package com.xian.quickStart;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

public class TesThreadAndInterrupt {
    private static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {
        /*
        原则：interrupt 打断线程，会更改目标线程的打断状态为true。
        Interrupt 打断阻塞状态（sleep，join，yield）中的线程的时候，
            被打断线程会抛出InterruptException,并自动清除打断标志（false）,且会被唤醒开始执行。
        Interrupt 打断因synchronized 抢锁阻塞的线程时，interrupt 只更改中断标记，并不能让因抢锁而阻断的线程开始执行。
        Interrupt 打断正常执行的线程，只会更改目标线程的打断状态为true，并不会抛出异常。
        Interrupt 打断被Park() 阻塞的线程，会直接唤醒目标线程，且目标线程的中断标记为true。

         */
        sleppThreadAndInterrupt();
        System.out.println("=============================");
        normalThreadAndInterrupt();
        System.out.println("=============================");
        syncThreadAndInterrupt();
        System.out.println("=============================");
        instanceInterruptAndStaticInterrupt();
        System.out.println("=============================");
        parkThreadAndInterrupt();
    }

    private static void sleppThreadAndInterrupt() throws InterruptedException {
        System.out.println("MainThread start");
        Thread thread = new Thread(() -> {
            System.out.println("subThread start");
            System.out.println("\tinterruptIdentification:" + Thread.currentThread().isInterrupted());//false
            try {
                System.out.println("subThread sleep");
                TimeUnit.SECONDS.sleep(10);
            } catch (InterruptedException e) {
                System.out.println("subThread is Interrupted");//false
                System.out.println("\tinterruptIdentification:" + Thread.currentThread().isInterrupted());
            }
            System.out.println("subThread RE_execute");
        });
        thread.start();
        TimeUnit.SECONDS.sleep(2);
        System.out.println("MainThread interrupt subThread");
        thread.interrupt();
        System.out.println("\tMain:interruptIdentification:" + thread.isInterrupted());//true
    }

    private static void normalThreadAndInterrupt() throws InterruptedException {
        System.out.println("MainThread start");
        Thread thread = new Thread(() -> {
            System.out.println("subThread start");
            while (!Thread.currentThread().isInterrupted()) ;//当线程不被中断的时候，模拟耗时的业务。
            if (Thread.currentThread().isInterrupted())
                System.out.println("\tSub:interruptIdentification:" + Thread.currentThread().isInterrupted());

        });
        thread.start();
        TimeUnit.SECONDS.sleep(2);
        System.out.println("MainThread interrupt subThread");
        thread.interrupt();
        System.out.println("\tMain:interruptIdentification:" + thread.isInterrupted());
    }

    private static void syncThreadAndInterrupt() throws InterruptedException {
        // 线程A先抢占锁并长期持有
        Thread tA = new Thread(() -> {
            synchronized (lock) {
                while (true) {
                }
            }
        });
        tA.start();
        Thread.sleep(100);

        // 线程B争抢同一把锁，陷入锁阻塞
        Thread tB = new Thread(() -> {
            synchronized (lock) {
                System.out.println("线程B拿到锁");
            }
        });
        tB.start();
        Thread.sleep(100);

        // 尝试打断正在抢锁阻塞的tB
        System.out.println("调用interrupt tB中断标记：" + tB.isInterrupted());
        tB.interrupt();
        System.out.println("已调用tB.interrupt()");
        System.out.println("tB中断标记：" + tB.isInterrupted());
    }

    public static void instanceInterruptAndStaticInterrupt() {
        Thread thread = Thread.currentThread();
        // 实例方法：只查状态，不清标记
        System.out.println(thread.isInterrupted() + "Thread.currentThread().isInterrupted()");
        // 静态方法：查状态 + 清空标记
        System.out.println(Thread.interrupted() + "Thread.interrupted()");
        // 再次查询已经被清空
        System.out.println("再次isInterrupted() = " + Thread.currentThread().isInterrupted());
    }

    private static void parkThreadAndInterrupt() throws InterruptedException {
        System.out.println("MainThread start");
        Thread thread = new Thread(() -> {
            System.out.println("subThread start");
            System.out.println("\tbeforeParkInterruptIdentification:" + Thread.currentThread().isInterrupted());//false
            LockSupport.park();
            System.out.println("subThread is Interrupted");//false
            System.out.println("\tafterParkInterruptIdentification:" + Thread.currentThread().isInterrupted());

            System.out.println("subThread RE_execute");
        });
        thread.start();
        TimeUnit.SECONDS.sleep(2);
        System.out.println("MainThread interrupt subThread");
        thread.interrupt();
        System.out.println("\tMain:subinterruptIdentification:" + thread.isInterrupted());//true
    }
}
