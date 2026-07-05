package com.xian.quickStart;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * 目标：理解 FutureTask 的使用方法。
 * 前置知识：线程 api可分为两类——执行类，任务类
 * - 执行类：Executor,Thread
 * - 任务类：Runnable(没有返回结果),Callable(具有返回结果),
 * FutureTask(包装Callable接口,是其他线程可以控制Callable线程的行为)
 */
public class FutureTask_Use {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
//        System.out.println(Thread.currentThread().getName() + "开始执行了");
//        //1. 创建一个 Callable 任务
//        Callable<Object> callable = new Callable<>(){
//            @Override
//            public Object call() throws Exception {
//                Thread.sleep(3000);
//                System.out.println("callable is running");
//                return "success"; //Callable 这里是有返回值的，Runnable 接口的实现类是没有返回值的
//            }
//        };
//
//        System.out.println(Thread.currentThread().getName() + "执行了callable");
//
//        //2.1 使用 FutureTask 包装Callable.方便其他线程对其进行操作
//        //一个 Future 代表一个异步执行结果
//        FutureTask<Object> futureTask = new FutureTask<>(callable);
//        new Thread(futureTask).start(); //开启新线程执行 futureTask 的任务
//
//        //region 2.2 直接在 main 线程执行 futureTask
//        /*
//         * 直接在 main 线程执行 futureTask 的话，该任务是嵌入main线程的，
//         * 调用 get() 会一直阻塞 main 线程。相当于同步执行。
//         */
//        //String res = (String)futureTask.get(); //get() 会阻塞执行任务的线程,直到任务执行结束.该方法有返回结果
////        futureTask.run() //run() 方法是没有返回结果的。
//
////        System.out.println("futureTask.get()的结果是：" + res);
//        //endregion
//
//        System.out.println(Thread.currentThread().getName() + "执行完毕");
    }
}

/**
 * Future 接口其他常用方法演示：isDone() / cancel() / get(timeout)
 */
class FutureTask_OtherMethods {

    private static final String TAG = "【OtherMethods】";

    public static void main(String[] args) throws Exception {
        demoIsDone();
        System.out.println("────────────────────────");
        demoCancel();
        System.out.println("────────────────────────");
        demoGetWithTimeout();
    }

    /**
     * 演示 isDone() —— 非阻塞地轮询任务是否完成
     */
    private static void demoIsDone() throws Exception {
        System.out.println(TAG + "演示 isDone()——轮询任务状态");

        FutureTask<String> task = new FutureTask<>(() -> {
            Thread.sleep(2000);
            return "success";
        });
        new Thread(task).start();

        // isDone() 不会阻塞，可以一边轮询一边干其他事
        while (!task.isDone()) {
            System.out.println(TAG + "任务还没完成，先干点别的事...");
            Thread.sleep(400);
        }
        System.out.println(TAG + "任务完成，结果：" + task.get());
    }

    /**
     * 演示 cancel() / isCancelled() —— 取消正在执行的任务
     */
    private static void demoCancel() throws Exception {
        System.out.println(TAG + "演示 cancel() / isCancelled()——取消任务");

        FutureTask<String> task = new FutureTask<>(() -> {
            for (int i = 0; i < 10; i++) {
                Thread.sleep(500);
                System.out.println(TAG + "任务执行中 i=" + i);
                // 检测中断信号，配合 cancel(true) 优雅退出
                if (Thread.currentThread().isInterrupted()) {
                    System.out.println(TAG + "检测到中断信号，提前结束");
                    return "interrupted";
                }
            }
            return "completed";
        });
        new Thread(task).start();

        Thread.sleep(1500); // 主线程等待 1.5s 后发起取消
        boolean ok = task.cancel(true);   // true = 允许中断正在执行的线程
        System.out.println(TAG + "cancel() 是否成功：" + ok);
        System.out.println(TAG + "isCancelled()：" + task.isCancelled());
        System.out.println(TAG + "isDone()：" + task.isDone());

        // 取消后 get() 会抛出 CancellationException
        try {
            task.get();
        } catch (java.util.concurrent.CancellationException e) {
            System.out.println(TAG + "任务已取消，get() 抛出了 CancellationException");
        }
    }

    /**
     * 演示 get(timeout, unit) —— 限时等待，超时则抛出 TimeoutException
     */
    private static void demoGetWithTimeout() throws Exception {
        System.out.println(TAG + "演示 get(timeout)——限时等待结果");

        FutureTask<String> task = new FutureTask<>(() -> {
            Thread.sleep(3000);
            return "success";
        });
        new Thread(task).start();

        // 只等 1 秒，任务需要 3 秒，必然超时
        try {
            String result = task.get(1, java.util.concurrent.TimeUnit.SECONDS);
            System.out.println(TAG + "拿到结果：" + result);
        } catch (java.util.concurrent.TimeoutException e) {
            System.out.println(TAG + "get(1s) 超时，任务还没完成，可以决定是否取消");
            task.cancel(true);
        }
    }


}
