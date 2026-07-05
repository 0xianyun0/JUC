package com.xian.quickStart;

import javax.sound.midi.SoundbankResource;
import java.util.Locale;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.LockSupport;

public class TestPark {
    public static void main(String[] args) throws InterruptedException {
        Thread main = Thread.currentThread();
        Thread sub = new Thread(() ->{
            System.out.println("------ subThreadExecute---------");
            LockSupport.park();
            System.out.println("------ subThreadWakeUp---------");
        });
        sub.start();
        Thread.sleep(2000);
        System.out.println("mainWakeUpSub");
        /*unpark() 中传入的必须是一个线程对象
        unPark() 唤醒线程,是给线程的许可置1.
        如果线程已park(已经置零),则唤醒线程继续执行,同时park执行消耗许可的逻辑置零
        如果先 unpark(),再 park(),先给线程发放许可置一,park()来直接消耗许可.线程继续执行.

        park()的执行逻辑是,看许可是不是1.是的话,消耗许可,置零.不是的话,直接阻塞线程
        */
        LockSupport.unpark(sub);
    }
}
