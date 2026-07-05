package com.xian.quickStart;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * 目标：理解 FutureTask 的使用方法。
 * 前置知识：线程 api可分为两类——执行类，任务类
 *      - 执行类：Executor,Thread
 *      - 任务类：Runnable(没有返回结果),Callable(具有返回结果),
 *              FutureTask(包装Callable接口,是其他线程可以控制Callable线程的行为)
 */
public class FutureTask_Use {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        System.out.println(Thread.currentThread().getName() + "开始执行了");
        Callable<Object> callable = new Callable<>(){

            @Override
            public Object call() throws Exception {
                Thread.sleep(3000);
                System.out.println("callable is running");
                return "success";
            }
        };
        System.out.println(Thread.currentThread().getName() + "执行了callable");
        FutureTask<Object> futureTask = new FutureTask<>(callable);
        new Thread(futureTask).start();
//        String res = (String)futureTask.get();
//        System.out.println("futureTask.get()的结果是：" + res);
//        futureTask.run();
        System.out.println(Thread.currentThread().getName() + "执行完毕");
    }
}
