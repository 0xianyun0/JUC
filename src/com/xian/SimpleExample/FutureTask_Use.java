package com.xian.SimpleExample;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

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
