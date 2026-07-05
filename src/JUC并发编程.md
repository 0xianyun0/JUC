# 一、基础概念

## 1.1 核心概念

- 进程是程序的运行实例，是资源分配的基本单位。线程是cpu调度的基本单位。
- **用户线程和守护线程的区别**：Java 中直接创建的线程就是用户线程，守护线程则是需要寄生在用户线程上，只有一个应用中的用户线程全部结束，守护线程才会结束。守护线程又叫后台线程。
- **join()**：join()会强行插队，会阻塞当前调用线程，直到 join() 的线程执行结束。
- **interrupt()**：
  - interrupt() 打断普通线程，会使线程状态变为被打断，仅仅是线程状态（使用isInterrupt() 方法判断为真）
  - interrupt() 打断睡眠线程，会唤醒该线程，但线程状态仍然是未打断，因为睡眠线程被中断会抛出`InterruptedException`，这时 JVM 会清楚线程的中断状态，所以在 catch 块中输出的状态是 false。
- **wait() 方法**：调用该方法会使当前线程进入等待，但要求当前线程必须持有此对象（wait() 调用者）的监视器锁才行，不然会抛出异常。
- **notify() 方法**：任意唤醒一个在此对象上等待的线程。
- **LockSupport 的方法和 Object 的 wait() 和 notify() 比较**：
  - LockSupport 不需要和同步代码块配合使用。
  - LockSupport 以 thread 为操作对象。
  - 操作更精准。
- interrupt() 中断 LockSupport 的 park() 方法后，线程的中断状态会变为 true，线程也会被唤醒。
- 两个线程竞争 Synchronized 的锁的时候，竞争失败的锁是 blocked 状态的。如果竞争的是 JUC包 的锁的时候，竞争失败的线程是 waiting 状态。
- Java 中的线程设计分为两个部分：
  1. 工作任务：Runnable[（详情）](#Runnable%20和%20Callable)、FutureTask 和 Callable[（详情）](#Runnable%20和%20Callable)
  2. 执行机制：Thread 和 Executor。

## 1.2 Runnable 和 Callable

- 两者都是用来实现一个线程任务的。
- Callable 可以返回执行结果，Runnable 无法返回执行结果。
- Callable 的 run() 方法会抛出一个异常，Runnable 的 run() 不会返回执行结果。
- 可以使用 Executors 将 Runnable 包装成一个 Callable。

### Callable 接口

- Callable 任务的执行需要先用 Future 包装后才能交给 Thread 或 Executor 执行。
  - 交给 Executor 执行的话只能用 submit() 不能用 execute()。
- Callable 的返回结果类型是 Future 的，调用对应的 get() 方法，会发生阻塞，直至线程任务返回。

### Future 接口

- 一个 Future 代表一个异步执行结果
- 提供 get() 方法获取执行的结果，该方法是阻塞的，直到结果返回。
- 提供 canal() 方法用于取消异步执行，但一旦任务完成，则不能取消。

  ![](assets/Pasted%20image%2020250502234110.png)

### FutureTask 类

- 线程任务类，代表一个可以取消的异步执行，并且能够拿到异步执行的结果。
- FutureTask 通常用来包装 Runnable 和 Callable。

## 1.3 jps 命令

| 命令             | 作用                  | 示例                                                                                                         |
| -------------- | ------------------- | ---------------------------------------------------------------------------------------------------------- |
| **jps**        | 查看PID + 简写进程名       | 12560 Main； 8920 RemoteMavenServer36 15204 Jps                                                             |
| **jps -l**（常用） | 查看完整启动类全路径，区分同名Main | 12560 com.hollysys.water.FieldMappingApplication ；8920 org.jetbrains.idea.maven.server.RemoteMavenServer36 |
| **jps -m**     | 查看项目启动端口、自定义参数      | 12560 Main --server.port=8085 --spring.profiles.active=dev                                                 |
| **jps -v**     | 查看JVM堆内存、GC虚拟机参数    | 12560 Main -Xms512m -Xmx1024m -XX:+UseG1GC                                                                 |
| **jps -lmv**   | 全能组合，查看全部信息         | 12560 com.hollysys.water.FieldMappingApplication --server.port=8085 -Xms512m                               |

## 1.4 jstack 命令

jstack 用于打印指定 Java 进程的线程堆栈信息，是排查线程死锁、线程挂起、CPU 飙高等问题的重要工具。

**基本用法**：

| 命令                | 作用                           |
| ----------------- | ---------------------------- |
| `jstack <pid>`    | 打印指定进程的线程堆栈快照                |
| `jstack -l <pid>` | 额外打印锁的持有信息（关于锁的附加信息）         |
| `jstack -F <pid>` | 当进程无响应时，强制打印堆栈（进程挂起时使用）      |
| `jstack -m <pid>` | 同时打印 Java 和 C/C++ 的堆栈帧（混合模式） |

**jstack 输出内容如何查看**：

1. **线程概况区**：每个线程以 `"线程名" nid=0x十六进制线程ID` 开头，后面跟着线程状态
2. **线程状态**：重点关注以下几种状态
   - **RUNNABLE**：线程正在运行或等待 CPU 时间片
   - **BLOCKED**：线程阻塞，等待获取监视器锁（synchronized）
   - **WAITING**：线程无限期等待（如 Object.wait()、LockSupport.park()）
   - **TIMED_WAITING**：线程有限期等待（如 Thread.sleep()、Object.wait(timeout)）
3. **锁信息**：`-l` 参数输出的锁附加信息中
   - `waiting to lock <0x...>`：线程正在等待获取该锁
   - `locked <0x...>`：线程已持有该锁
   - `waiting on <0x...>`：线程在该对象的等待集上等待（调用了 wait()）
4. **死锁检测**：如果存在死锁，jstack 会在输出末尾打印 `Found one Java-level deadlock:`，并列出死锁线程和持有/等待的锁

> 先用 `jps -l` 查到目标进程的 PID，再用 `jstack <pid>` 打印堆栈信息。

**示例**：以下是一段 `jstack -l 12560` 的输出片段，涵盖了上面提到的各个知识点

```text
// ========== 1. RUNNABLE 线程 ==========
"http-nio-8085-exec-1" #25 daemon prio=5 os_prio=0 tid=0x000000001f3a2800 nid=0x4510 runnable [0x0000000020dfe000]
   java.lang.Thread.State: RUNNABLE
        at java.net.SocketInputStream.socketRead0(Native Method)
        at com.hollysys.water.controller.UserController.list(UserController.java:35)
        ...

// ========== 2. BLOCKED 线程（等待获取锁） ==========
"Thread-A" #30 prio=5 os_prio=0 tid=0x000000001f3a3800 nid=0x3a14 waiting for monitor entry [0x0000000020efe000]
   java.lang.Thread.State: BLOCKED (on object monitor)
        at com.hollysys.water.service.OrderService.create(OrderService.java:48)
        - waiting to lock <0x000000076b5e0a80> (a java.lang.Object)
        ...

// ========== 3. 持有锁的线程 ==========
"Thread-B" #31 prio=5 os_prio=0 tid=0x000000001f3a4000 nid=0x3a15 runnable [0x0000000020ffe000]
   java.lang.Thread.State: RUNNABLE
        at com.hollysys.water.service.OrderService.update(OrderService.java:62)
        - locked <0x000000076b5e0a80> (a java.lang.Object)
        ...

// ========== 4. WAITING 线程（调用了 wait()） ==========
"Thread-C" #32 prio=5 os_prio=0 tid=0x000000001f3a5000 nid=0x3a16 in Object.wait() [0x00000000210fe000]
   java.lang.Thread.State: WAITING (on object monitor)
        at java.lang.Object.wait(Native Method)
        - waiting on <0x000000076b5e0a80> (a java.lang.Object)
        ...

// ========== 5. TIMED_WAITING 线程（调用了 sleep()） ==========
"Scheduled-Task" #35 daemon prio=5 os_prio=0 tid=0x000000001f3a6000 nid=0x3a18 waiting on condition [0x00000000212fe000]
   java.lang.Thread.State: TIMED_WAITING (sleeping)
        at java.lang.Thread.sleep(Native Method)
        at com.hollysys.water.task.SyncTask.run(SyncTask.java:18)
        ...

// ========== 6. 死锁检测（输出末尾） ==========
Found one Java-level deadlock:
=============================
"Thread-A":
  waiting to lock <0x000000076b5e0a80> (a java.lang.Object),
  which is held by "Thread-B".
"Thread-B":
  waiting to lock <0x000000076b5e1c00> (a java.lang.Object),
  which is held by "Thread-A".

Found 1 deadlock.
```

**逐段解读**：

- **第1段**：`http-nio-8085-exec-1` 状态为 RUNNABLE，正在执行 `socketRead0`，是正常的业务线程
- **第2段**：Thread-A 状态为 BLOCKED，`waiting to lock <0x...a80>` 表示它在等待地址为 `a80` 的对象锁
- **第3段**：Thread-B 状态为 RUNNABLE，`locked <0x...a80>` 表示它持有了地址为 `a80` 的对象锁——正是 Thread-A 等待的那把锁
- **第4段**：Thread-C 状态为 WAITING，`waiting on <0x...a80>` 表示它调用了该对象的 `wait()` 方法，进入等待集
- **第5段**：Scheduled-Task 状态为 TIMED_WAITING (sleeping)，表示调用了 `Thread.sleep()`
- **第6段**：jstack 在末尾检测到死锁——Thread-A 等 Thread-B 持有的锁，Thread-B 等 Thread-A 持有的锁，形成循环等待

---

# 二、FutureTask & Callable 详解

## 2.1 Callable — 任务定义

带返回值的函数式接口，定义"要做什么"：

```java
@FunctionalInterface
public interface Callable<V> {
    V call() throws Exception;
}
```

- `Callable` 只描述业务逻辑，本身**不能被线程执行**
- 类比 `Runnable`，区别是有返回值且能抛异常

## 2.2 FutureTask — 任务包装器

```java
public class FutureTask<V> implements RunnableFuture<V>
```

`RunnableFuture` 继承了 `Runnable` 和 `Future`，所以 `FutureTask` 能做两件事：

1. **被线程执行**（`Runnable`）
2. **查询/控制结果**（`Future`）

```java
FutureTask<Object> futureTask = new FutureTask<>(callable);  // 包装任务
new Thread(futureTask).start();                               // 启动执行
String res = futureTask.get();                                // 阻塞等待结果
```

## 2.3 三者关系

```
Callable<V>（业务逻辑）
    ↓ 传给构造函数
FutureTask<V>（代理/包装器）
    ├── 实现了 Runnable → 可以被线程执行
    └── 实现了 Future<V> → 可以查询、等待、取消
```

**`FutureTask` 的本质**：把 `Callable` 包装成一个"既能被执行，又能查结果"的对象，充当线程间传递异步结果的工具。

---

## 2.4 Future 接口的 5 个方法

**1. 状态查询**
- `isDone()`：任务是否完成（正常结束 / 异常 / 取消，都算完成）
- `isCancelled()`：任务是否被取消

**2. 控制操作**
- **`cancel(boolean mayInterruptIfRunning)`**
  - 任务已完成或已取消 → 返回 `false`，什么也不做
  - 任务**未开始** → 直接取消，永远不会执行
  - 任务**正在执行** → `mayInterruptIfRunning=true` 时中断线程，否则继续执行完
  - 任务完成后**不可取消**

> 返回值不等于最终状态，确认取消请用 `isCancelled()`。

**3. 获取结果**
- **`get()`** — 阻塞等待结果
  - 任务未完成时阻塞调用线程
  - 任务完成后返回结果
  - 任务抛出异常时包装为 `ExecutionException`
- **`get(long timeout, TimeUnit unit)`** — 带超时的阻塞等待
  - 超时后仍未完成则抛出 `TimeoutException`
  - 完成后返回结果

---

## 2.5 常见误区

**误区1：`new FutureTask(callable)` 就会自动执行**
`FutureTask` 本身不会运行，必须通过 `new Thread(futureTask).start()` 或 `executor.execute(futureTask)` 启动。

**误区2：`futureTask.run()` 会开新线程**
`run()` 是普通方法调用，**直接在当前线程同步执行**，等价于调用 `callable.call()`。要异步执行必须用 `start()`。

**误区3：`get()` 会非阻塞等待**
`get()` 一定会阻塞当前线程直到任务完成，这是它的设计行为。阻塞的目的是让调用线程能拿到异步计算的结果。

---

## 2.6 典型使用模式

```java
Future<String> future = executor.submit(task);  // 提交任务，开始异步执行
doOtherThings();                                 // 主线程继续做别的事
String result = future.get();                    // 需要结果时才阻塞等待
```

## 2.7 Happens-Before 保证

异步计算中的操作**先发生于**对应 `Future.get()` 之后的代码。`get()` 之后一定能看到异步计算的所有结果。

---

# 三、线程池

## 3.1 基本使用

- Executor 的 submit() 有返回结果，execute() 没有返回结果。
- 创建线程池的时候，并不会立马创建线程，只有提交向线程池提交了任务后才会在线程池中创建线程。如果想在创建线程之后，立马创建线程，则需要调用该线程池对象的`prestartCoreThread()`（初始化一个核心线程）或`prestartAllCoreThreads()` （初始化所有的核心线程）。

## 3.2 线程池的七大参数

| # | 参数 | 说明 |
|---|------|------|
| 1 | `int corePoolSize` | 核心线程数（最少的线程数），即使这些线程处于空闲状态也不会被销毁，除非设置了 `allowCoreThreadTimeOut`为true。 |
| 2 | `BlockingQueue<Runnable> workQueue` | 任务队列，当核心线程全部繁忙的时候，由 submit 和 execute 提交的 Runnable 任务都会放任务队列中，等待被核心线程执行。 |
| 3 | `int maximumPoolSize` | 指定线程池中允许存在的最大线程数，当核心线程数和任务队列都满了之后，线程池会临时追加线程，直到线程总数达到 maximumPoolSize 这个上限。 |
| 4 | `long keepAliveTime` | 线程空闲时间，如果一个线程处于空闲状态，并且当前的线成熟大于 corePoolSize ，那么指定时间内，这个空闲线程就会被销毁。 |
| 5 | `TimeUnit unit` | 线程空闲时间 keepAlivetime 的时间单位。 |
| 6 | `ThreadFactory threadFactory` | 线程工厂，用于创建线程，一般采用默认即可，也可以自定义实现。 |
| 7 | `RejectedExecutionHandler handler` | 拒绝策略，当任务太多来不及处理时，如何拒绝任务。拒绝策略是对线程池的保护措施，当核心线程数、任务队列、最大线程数都满了之后，就需要根据"拒绝策略"来拒绝任务。 |

### JDK 内置四种拒绝策略

1. **AbortPolicy**（默认）— 丢弃任务并抛出异常
2. **DiscardPolicy** — 直接丢弃任务，不会抛出异常。
3. **DiscardOldestPolicy** — 丢弃任务队列中最靠前的任务（最老的任务）
4. **CallerRunsPolicy** — 交给任务调用者线程来执行当前的任务，这中策略可以让所有的任务都得到执行。
5. 除了以上四种。还可以实现 `RejectedExecutionHandler` 来自定义拒绝策略。

> 在实际生产环境中不推荐使用 Executors 创建线程，因为它创建线程的等待队列大小是整型的最大值，性能开销太大。

## 3.3 源码相关解读

- **ctl** 是线程池中非常重要的变量，有两个含义：一是线程池的运行状态；二是线程池的工作线程数。高位代表状态，低位代表线程数。
  ctl 是成员变量，存在线程安全的问题。那么它是如何解决的呢？通过 cas + volatile 保证该变量的原子性。
  - Synchronize 适合写多读少
  - cas + volatile 适合读多写少

### 线程池中线程数的多少

- **CPU密集型任务**：线程数 = CPU核心数 + 1
- **IO密集型任务**：线程数 = CPU核心数 \* 2

### 线程池关闭

| 方法 | 停止接收新任务 | 正在执行的任务 | 任务队列中的任务 | 返回值 |
|------|:---:|:---:|:---:|------|
| `shutdownNow()` | ✅ | interrupt 中断 | 忽略不执行 | 返回未执行的任务集合 |
| `shutdown()` | ✅ | 继续执行直至完成 | 继续执行直至完成 | — |

---

# 四、Synchronized

## 4.1 概述

- 类锁
- 对象锁

## 4.2 对象在 JVM 中的内存结构

![](assets/Pasted%20image%2020250427113317.png)

- **对象头（Mark Word）**：用于存储对象自身的运行时数据，如哈希码、GC分代年、锁状态标志、线程持有的锁、偏向线程 id 等。

  ![](assets/Pasted%20image%2020250427113528.png)

## 4.3 偏向锁

同一时刻只有一个线程获取锁（假定每次访问都是同一个线程）

- 在没有多线程竞争时，访问 Synchronize 的代码块会使用偏向锁。
- 在只有一个线程的环境下。只有在第一次访问 Synchronize 代码块的时候才会设置锁对象的`Object Header`，后面访问只会检查一下对象头，提升了性能。

  ![](assets/Pasted%20image%2020250429222501.png)

- 偏向锁没有释放的概念。偏向锁不会主动去释放锁，只有出现锁竞争的时候，才会出现释放锁的概念（锁被其他线程抢去）
- 当执行偏向锁时，有其他线程竞争，Synchronize 便会升级为**轻量级锁**。

## 4.4 轻量级锁

没有抢到锁的线程，进行一定次数的自旋，默认是10次。

- **自适应自旋锁**：即自旋的次数是不固定的，而是由前一次在同一个锁上的自旋时间及锁的拥有者的状态来决定，如果在同一个锁对象上，自旋等待刚刚成功获得过锁，并且持有锁的线程正在运行中，那么虚拟机就会认为这次自旋也是很有可能再次成功，进而它将允许自旋等待持续相对更长的时间来获取锁，如果对于某个锁，自旋很少成功获得过，那在以后尝试获取这个锁时将可能省略掉自旋过程，直接阻塞线程，避免浪费CPU资源；

### 加锁过程

当线程进入同步代码块时，如果锁对象是无锁状态：

1. 虚拟机会再当前线程的栈帧中创建一个`Lock Record`（锁记录空间），用于存储锁对象目前的 Mark Word。官方称之为 `Displaced Mark Word`
2. 复制锁对象的 Mark Word 到 Lock Record 中。
3. 虚拟机通过 CAS 操作尝试将锁对象的 Mark Word 更新为指向 Lock Record 的指针，并将 Lock Record 中的 owner 指向锁对象的 Mark Word。
4. 如果上面的步骤3成功，则需要将锁对象的锁标记设置为00。这样则表示当前线程已经持有了锁对象，且锁类型为轻量级锁
5. 如果上面的步骤3失败，虚拟机首先会检查锁对象的 Mark Word（指向栈帧中的锁记录指针）是否指向当前的线程的栈帧，如果是则说明当前线程已经拥有了同步锁，那就可以进入同步代码继续执行；否则，则说明多个线程竞争锁，并且很激烈，此时就会升级为**重量级锁**。

## 4.5 重量级锁

- Java 中每个对象都存在着一个 monitor 与之关联，monitor 是 C++编写的，在 hotspot 虚拟机源码 ObjectMonitor.hpp 文件中实现了 monitor，每个 Java 对象中都会内置一个ObjectMonitor 对象；
- 当 Synchronize 升级为重量级锁的时候，锁对象就会和一个 monitor 关联，即Mark Word 中的 monitor 指向一个 ObjectMonitor

  ![](assets/Pasted%20image%2020250430004244.png)

- monitor 对象被称为管程或者监视器锁，monitor 提供了一种排它互斥访问机制，保证每个时间点上最多只有一个线程会执行同步方法。

---

## 4.6 synchronized 底层原理详解

synchronized是Java提供的原子性内置锁，这种内置的并且使用者看不到的锁也被称为**监视器锁**。

使用synchronized之后，会在编译之后在同步的代码块前后加上`monitorenter`和`monitorexit`字节码指令，他依赖操作系统底层互斥锁实现。他的作用主要就是实现原子性操作和解决共享变量的内存可见性问题。

执行monitorenter指令时会尝试获取对象锁，如果对象没有被锁定或者已经获得了锁，锁的计数器+1。此时其他竞争锁的线程则会进入等待队列中。执行monitorexit指令时则会把计数器-1，当计数器值为0时，则锁释放，处于等待队列中的线程再继续竞争锁。

synchronized是排它锁，当一个线程获得锁之后，其他线程必须等待该线程释放锁后才能获得锁，而且由于Java中的线程和操作系统原生线程是一一对应的，线程被阻塞或者唤醒时会从用户态切换到内核态，这种转换非常消耗性能。

从内存语义来说，加锁的过程会清除工作内存中的共享变量，再从主内存读取，而释放锁的过程则是将工作内存中的共享变量写回主内存。

实际上大部分时候我认为说到monitorenter就行了，但是为了更清楚的描述，还是再具体一点。

如果再深入到源码来说，synchronized实际上有两个队列waitSet和entryList：

1. 当多个线程进入同步代码块时，首先进入entryList
2. 有一个线程获取到monitor锁后，就赋值给当前线程，并且计数器+1
3. 如果线程调用wait方法，将释放锁，当前线程置为null，计数器-1，同时进入waitSet等待被唤醒，调用notify或者notifyAll之后又会进入entryList竞争锁
4. 如果线程执行完毕，同样释放锁，计数器-1，当前线程置为null

---

# 五、Java 内存模型（JMM）

Java 内存模型和[内存结构](Java虚拟机.md#5.%20JVM%20中内存区域如何划分)不是同一个概念，Java内存模型来自 JSR-133 规范。是一个抽象的概念，和多线程相关。定义了线程对共享变量读写操作时的行为规范，通过这些规则来规范对内存的读写操作，从而保证多线程对共享数据操作的原子性、可见性、有序性。

- 所有的变量都存储在主内存中，每个线程都可以访问。
- 每个线程都有自己的私有内存。
- 每个线程的私有内存保存了该线程中用到的主内存变量的副本。
- 线程对变量的所有操作都必须在工作内存中进行，不能直接操作主内存。
- 不同线程间，无法直接访问其他线程的私有内存。

  ![](assets/Pasted%20image%2020250430114406.png)

---

# 六、单例模式

单例模式首先需要私有化构造器。

## 6.1 饿汉式（提前创建好对象）

- **防止反射攻击**：在默认构造器中直接加入单例对象是否为空的检查，如果为空则抛出异常。
- **防止反序列化攻击**：单例对象提供一个 `readResolve()`方法，返回单例对象。

## 6.2 懒汉式（要的时候再创建对象）

- **防止反射攻击**：添加一个新的类变量 `flag`，数据类型为 boolean 。在默认构造器中添加一下逻辑：

```java
private static boolean  flag = true;
private LazyModel_Reject(){
    if (flag){//正常创建对象并将标志改为false
        flag = false;
    }else {
        throw new RuntimeException("不允许创建多个实例");
    }
}
```

- **防止序列化攻击**：在防止反射攻击的基础上，新增`readResolve()`方法，返回单例对象。

## 6.3 静态代码块

（原理和饿汉式相似，都是提前创建好单例对象）

- **防止反射攻击**：在默认构造器中加入单例对象是否为空的检查，如果为空的话，则抛出异常。
- **防止序列化攻击**：在防止反射攻击的基础上，新增`readResolve()`方法，返回单例对象。

## 6.4 静态内部类

（原理和懒汉式类似，都是在需要的时候再创建单例对象）

- **防止序列化攻击**：在防止反射攻击的基础上，新增`readResolve()`方法，返回单例对象。
- **防止反射攻击**：添加一个新的类变量 `flag`，数据类型为 boolean 。在默认构造器中添加一下逻辑：

```java
public class LazyModel_StaticInner {
    private static boolean flag = true;

    private LazyModel_StaticInner() {
        if (flag) {
            flag = false;
        } else {
            throw new RuntimeException("不允许创建多个实例");
        }
    }

    //静态内部类不会随着外部类发生类加载而加载
    private static class LazyHolder {
        //静态内部类的静态成员变量会随着类加载而加载，只会初始化一次
        private static final LazyModel_StaticInner INSTANCE = new LazyModel_StaticInner();
    }

    public static LazyModel_StaticInner getInstance() {
        return LazyHolder.INSTANCE;
    }
}
```

## 6.5 枚举实现单例

- 枚举天然防止反射攻击，不能通过反射创建枚举对象。
- 枚举天然防止反序列化攻击。
