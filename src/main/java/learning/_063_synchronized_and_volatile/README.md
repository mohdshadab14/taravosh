# 063 – synchronized and volatile

Complete learning notes on **synchronized** and **volatile** in Java: what problems they solve, what they guarantee (and what they do NOT), how they relate to the Java Memory Model, and when to use something else.

Read this README, run the demos in `learn/`, then work through the assignments in `assignments/` (each has self-checking JUnit tests).

## Folder structure

Same convention as the JUnit topic: **classes in `src/main`**, **JUnit tests in `src/test`**, same topic folder in both. The demos are runnable classes with a `main` method, so they live in `src/main`; only the assignment checks are JUnit tests.

```
taravosh/
└── src/
    ├── main/java/learning/063-synchronized-and-volatile/
    │   ├── README.md                                    these notes
    │   ├── learn/                                       DEMOS (run the main method of each)
    │   │   ├── ThreadUtil.java                              helper: start N threads together, timing, sleep
    │   │   ├── Demo01_RaceCondition.java                    count++ loses updates
    │   │   ├── Demo02_SynchronizedMethod.java               synchronized methods, instance vs static, = synchronized(this)
    │   │   ├── Demo03_SynchronizedBlock.java                private lock objects, small critical sections, fine-grained locks
    │   │   ├── Demo04_InstanceVsClassLock.java              timings prove WHICH lock is used
    │   │   ├── Demo05_Reentrancy.java                       a thread can re-acquire a lock it holds
    │   │   ├── Demo06_VisibilityProblem.java                missing volatile: worker never stops
    │   │   ├── Demo07_VolatileVisibility.java               the fix: volatile / synchronized / AtomicBoolean
    │   │   ├── Demo08_VolatileNotAtomic.java                volatile ++ is still not atomic
    │   │   ├── Demo09_VolatilePublication.java              ordering, immutable snapshots, two volatile fields != atomic pair
    │   │   ├── Demo10_WaitNotify.java                       wait/notifyAll producer-consumer buffer
    │   │   ├── Demo11_Deadlock.java                         deadlock, detection with ThreadMXBean, lock ordering fix
    │   │   ├── Demo12_SingletonAndDoubleCheckedLocking.java broken / synchronized / DCL+volatile / holder / enum
    │   │   ├── Demo13_CountersCompared.java                 synchronized vs ReentrantLock vs Atomic vs LongAdder vs volatile
    │   │   ├── Demo14_SynchronizedCollections.java          compound actions on "thread-safe" collections
    │   │   └── Demo15_HappensBefore.java                    start/join/Future/latch/final edges
    │   └── assignments/                                 CLASSES TO COMPLETE (stubs with TODO)
    │       ├── SafeCounter.java, LockedCounter.java         (1) synchronized method vs private lock
    │       ├── Account.java, Bank.java                      (2) deadlock-free transfer
    │       ├── StoppableWorker.java                         (3) volatile stop flag
    │       ├── BoundedBuffer.java                           (4) wait/notifyAll
    │       ├── LazySingleton.java, HolderSingleton.java     (5) DCL + volatile, holder idiom
    │       ├── Settings.java, ConfigHolder.java             (6) volatile snapshot + synchronized writers
    │       └── Assignment07_PredictAndExplain.java          (7) written questions (no tests)
    │
    └── test/java/learning/063-synchronized-and-volatile/assignments/
        ├── ConcurrencyTestSupport.java                  test helper (start N threads, rethrow worker failures)
        ├── Assignment01_CountersTest.java
        ├── Assignment02_BankTest.java
        ├── Assignment03_StoppableWorkerTest.java
        ├── Assignment04_BoundedBufferTest.java
        ├── Assignment05_SingletonsTest.java
        └── Assignment06_ConfigHolderTest.java
```

**Packages:** `learning.synchronizedandvolatile.learn` and `learning.synchronizedandvolatile.assignments`, the same name in `src/main` and `src/test`. The folder name `063-synchronized-and-volatile` is not a legal package name, so IntelliJ may show the hint "package name does not correspond to the file path". It is harmless.

**No `pom.xml` change is needed** (JUnit comes with `spring-boot-starter-test`). `learning` is a sibling of `com.sha.taravosh`, so Spring does not scan these classes.

### How to run

**Demos** (they have `main` methods): in IntelliJ open a `Demo..` class and click the green arrow next to `main`. Or from the project root:

```
./mvnw -q compile
java -cp target/classes learning.synchronizedandvolatile.learn.Demo01_RaceCondition
```

**Assignments** (JUnit): right-click a test class -> Run, or

```
./mvnw -Dtest='learning.synchronizedandvolatile.assignments.*' test
./mvnw -Dtest=Assignment02_BankTest test
```
The assignment tests are RED until you complete the stubs. To keep your normal build green while you work, exclude them: `./mvnw test -Dtest='!learning.synchronizedandvolatile.assignments.*'`.

### Notes about running concurrency demos

- Concurrency bugs are **non-deterministic**. Some demos show a bug ("lost updates", "worker never stops"); numbers differ on every run and between machines. That is the lesson.
- On a **single-core or lightly loaded machine** the plain `count++` race may print `lost=0`. The bug is still there, it is just not triggered. Demo01 and Demo08 therefore also contain a "widened window" variant (a `Thread.yield()` between read and write) that shows lost updates on ANY machine.
- Demo06 (missing `volatile`) relies on the JIT compiler optimizing a hot loop. On HotSpot it reproduces reliably, but the Java Memory Model does not guarantee either outcome.
- Timings in Demo04 and Demo13 depend on hardware and JIT warm-up; compare orders of magnitude, not exact numbers.
- The demos were compiled and run on JDK 21. The assignment tests were verified against reference solutions (green, repeated runs), against the shipped stubs (red) and against typical wrong solutions (caught: naive lock order, locking on `this` instead of a private lock, non-volatile DCL field, non-volatile flag). Maven Central was not reachable where this was created, so the JUnit tests were executed with a small stand-in for the JUnit API; the first real `./mvnw test` on your machine uses the JUnit version managed by your Spring Boot version.

---

## Table of contents
1. Why concurrent code breaks: atomicity, visibility, ordering
2. The Java Memory Model and happens-before
3. Race condition vs data race
4. synchronized
5. wait / notify / notifyAll (guarded blocks)
6. volatile
7. synchronized vs volatile vs Atomic vs Lock vs final
8. Safe publication and immutability
9. Double-checked locking and singletons
10. Deadlock, livelock, starvation
11. Thread-safe collections and compound actions
12. Beyond synchronized and volatile
13. Debugging and testing concurrent code
14. Common mistakes
15. Interview questions
16. `learn/` folder: demo guide
17. `assignments/` folder: assignment guide
18. Quick reference

---

## 1. Why concurrent code breaks

When several threads read and write the **same mutable variable**, three different things can go wrong. They need different tools, so learn to name them.

| Problem | Meaning | Example | Fixed by |
|---|---|---|---|
| **Atomicity** | A compound action (several steps) is interleaved with other threads | `count++` = read, add, write; check-then-act (`if (!map.contains(k)) map.put(k,v)`) | `synchronized`, `Lock`, `Atomic*`, concurrent collections |
| **Visibility** | A write made by one thread is not seen (or seen late) by another | Stop flag never observed; stale value read from a register/CPU cache | `volatile`, `synchronized`, `Atomic*`, `final`, happens-before edges |
| **Ordering** | The compiler/JIT/CPU reorders instructions; another thread sees effects in a different order | Reference to a half-constructed object published before its fields are written | `volatile`, `synchronized`, `final` |

Why this happens: each core has registers and caches, the JIT may keep a field in a register or hoist a read out of a loop, and compilers and CPUs reorder instructions as long as the result is the same **for a single thread**. None of this is visible in single-threaded code.

Rule of thumb:
- **`synchronized` gives all three** (atomicity of the block, visibility, ordering).
- **`volatile` gives only visibility and ordering** for ONE variable, never atomicity of compound actions.

---

## 2. The Java Memory Model (JMM) and happens-before

The JMM (JLS chapter 17, strengthened by JSR-133 in Java 5) says exactly when one thread is guaranteed to see another thread's writes.

> **A happens-before B** means: everything A did is visible to B, and A is ordered before B.

If there is **no** happens-before edge between a write and a read of the same variable, the read may see the old value, the new value, or (for reordered writes) a mixture. That situation is called a **data race**.

### The happens-before rules (the ones you need)

| Rule | Edge |
|---|---|
| **Program order** | In one thread, each action happens-before every later action of that thread |
| **Monitor lock** | `unlock` of a monitor happens-before every later `lock` of the SAME monitor |
| **Volatile variable** | A write to a volatile variable happens-before every later read of that variable |
| **Thread start** | `Thread.start()` happens-before every action in the started thread |
| **Thread termination** | All actions in a thread happen-before another thread's successful `join()` / `isAlive()==false` on it |
| **Interruption** | `interrupt()` happens-before the interrupted thread detects it |
| **Transitivity** | If A hb B and B hb C then A hb C |
| **Executors / Futures** | Submitting a task hb its execution; its actions hb `Future.get()` returns |
| **java.util.concurrent** | `countDown()` hb `await()`; actions before putting into a concurrent collection hb actions after taking it out |
| **final fields** | Correctly constructed objects publish their `final` fields safely (freeze at end of constructor) |

**Transitivity is the key to "piggybacking":** a plain write that precedes a volatile write (or an unlock) becomes visible to any thread that later reads that volatile (or locks that monitor). See Demo09 Part 1 and Demo15.

### Reordering and "roach motel"
Compilers and CPUs may reorder independent instructions. `synchronized` and `volatile` act as barriers: code may move INTO a synchronized block (roach motel: easy to enter, hard to leave), but not out of it. A volatile write cannot be reordered with earlier writes; a volatile read cannot be reordered with later reads.

### What the JMM guarantees without any synchronization
- Reads and writes of **references** and of **primitives except `long`/`double`** are atomic (you never see half a reference/int).
- Reads and writes of `long`/`double` that are NOT volatile are, by the specification, allowed to be split in two 32-bit halves ("word tearing"). 64-bit HotSpot does not do this in practice, but do not rely on it; `volatile long` is guaranteed atomic.
- Nothing about visibility or ordering.

---

## 3. Race condition vs data race

| | Race condition | Data race |
|---|---|---|
| Definition | Correctness depends on timing/interleaving of threads | Two threads access the same variable, at least one writes, and there is NO happens-before ordering between the accesses |
| Level | Logic bug (can occur even if every access is synchronized, e.g. check-then-act across two calls) | Memory-model violation (always a bug, behaviour is not defined by the JMM) |
| Example | `if (!map.containsKey(k)) map.put(k, v)` on a synchronized map | Reading a plain `boolean running` that another thread writes |
| Fix | Make the compound action atomic | Add synchronization / volatile / publish safely |

A program can have a race condition without a data race (all accesses locked but the sequence not atomic) and a data race without an obvious race condition (a stale flag).

---

## 4. synchronized

### 4.1 What it guarantees
Every Java object has an **intrinsic lock** (also called **monitor**). Entering a `synchronized` block/method acquires it, leaving releases it (even when an exception is thrown).

1. **Mutual exclusion**: only one thread at a time can hold a given lock -> the guarded code is **atomic** with respect to other code guarded by the SAME lock.
2. **Visibility**: unlock hb later lock of the same monitor -> everything done inside is visible to the next thread that locks it.
3. **Ordering**: code is not reordered out of the block.

**The guarantee only holds between threads that use the SAME lock.** Locking different objects protects nothing. And BOTH writers and readers must synchronize (on the same lock), otherwise the reader has no happens-before edge.

### 4.2 The three forms and which lock they use

```java
class Example {
    synchronized void a() { }                        // lock: this
    static synchronized void b() { }                 // lock: Example.class
    void c() { synchronized (this) { } }             // lock: this         (same as a())
    void d() { synchronized (Example.class) { } }    // lock: Example.class (same as b())
    private final Object lock = new Object();
    void e() { synchronized (lock) { } }             // lock: the private object
}
```

| Question | Answer |
|---|---|
| Two threads call `a()` on the SAME object | Serialised (same lock `this`) |
| Two threads call `a()` on DIFFERENT objects | Run in parallel (different locks) |
| `a()` and `c()` on the same object | Serialised |
| `a()` and `b()` | Run in parallel (`this` vs `Example.class`) |
| `b()` called twice (any objects) | Serialised (one class lock) |
| `a()` and an unsynchronized method | The unsynchronized one is NOT blocked and has no guarantees |

Demo04 proves this with timings. Notes:
- Constructors cannot be `synchronized` (use a block inside).
- The `synchronized` modifier is not part of the method signature; an overriding method is not automatically synchronized.
- `synchronized` is only legal on methods and blocks, never on fields or variables.

### 4.3 Reentrancy
A thread that already holds a lock can acquire it again (the JVM keeps a hold count). Without this, a synchronized method calling another synchronized method of the same object, recursion, or an override calling `super.method()` would deadlock with itself. The lock is released when the hold count returns to zero. See Demo05.

### 4.4 Choosing the lock object

| Lock | Verdict |
|---|---|
| `private final Object lock = new Object();` | **Best.** Nobody outside can lock it. |
| `this` | Convenient (synchronized methods), but outside code can also `synchronized(yourObject)` and block you or cause deadlocks |
| a **String literal** | **Never.** Interned: unrelated code in the whole JVM may lock the same object |
| a **boxed Integer/Long/...** | **Never.** Cached/shared instances; `counter++` creates a NEW object so the lock changes under you |
| a **non-final field** | **Never.** If the reference changes, threads lock different objects |
| `Class` object of a public class | Risky: shared with any other code that locks it |
| `Thread` objects | Avoid: `join()` and the JVM use their monitor |

### 4.5 Critical-section design
- Keep the synchronized region **as small as possible**: compute outside, update shared state inside (Demo03).
- **Do not call alien code** (callbacks, listeners, overridable methods, I/O, `sleep`) while holding a lock: it can block for long or take other locks and deadlock.
- Use **one lock per independent piece of state** (fine-grained locking), but then you must think about lock ordering (section 10).
- Guard each shared variable with ONE lock consistently and document it ("guarded by `lock`").
- Synchronize **reads** as well as writes.
- `Thread.sleep()` and `Thread.yield()` do NOT release locks; `wait()` does (only that monitor).

### 4.6 Limits of synchronized
- No `tryLock`, no timeout, no way to interrupt a thread that is waiting to enter.
- No fairness guarantee (a waiting thread can starve).
- Block-structured: acquire and release must be in the same method scope.
- Only one condition queue per monitor (`wait/notify`).
- For these needs use `java.util.concurrent.locks` (section 12).

### 4.7 Cost
- Uncontended locking is cheap on modern JVMs (thin locks, lock elision when escape analysis proves the object is thread-local, lock coarsening). Biased locking was disabled by default in JDK 15 and has since been removed.
- Contended locking is expensive: the thread may be parked/unparked by the OS. Measure before optimizing (Demo13).

---

## 5. wait / notify / notifyAll (guarded blocks)

Monitors also provide a way for threads to wait for a condition. These are methods of `Object`:

| Method | Meaning |
|---|---|
| `wait()` | Release the monitor, sleep until notified (or interrupted), then **re-acquire** the monitor before returning |
| `wait(ms)` | Same, with a timeout |
| `notify()` | Wake ONE arbitrary waiting thread |
| `notifyAll()` | Wake ALL waiting threads (they compete for the lock) |

Rules (Demo10, Assignment 4):
1. Call them **only while holding the object's monitor**, otherwise `IllegalMonitorStateException`.
2. **Always `wait()` in a `while` loop** that re-checks the condition: spurious wakeups exist, and another thread may have changed the state before you got the lock back. Never use `if`.
3. Change the condition and notify **while holding the lock**.
4. Prefer `notifyAll()`; `notify()` is only safe when all waiters wait for the same condition and any one of them can proceed (a lost or mis-targeted `notify` leaves threads waiting forever).
5. `wait()` releases ONLY the monitor it is called on; other locks you hold stay held ("nested monitor lockout").
6. Handle `InterruptedException`: restore the interrupt flag (`Thread.currentThread().interrupt()`) or propagate.

```java
synchronized T take() throws InterruptedException {
    while (items.isEmpty()) {      // WHILE
        wait();
    }
    T item = items.remove();
    notifyAll();                   // state changed: tell producers there is space
    return item;
}
```
In new code prefer `BlockingQueue`, `Semaphore`, `CountDownLatch` or `Lock` + `Condition`; but you must understand wait/notify because they are the foundation (and an interview classic).

---

## 6. volatile

### 6.1 What it guarantees
Declaring a field `volatile` means:

1. **Visibility**: every read sees the most recent write by any thread (a write hb every later read of that field). The JIT cannot cache it in a register or hoist the read out of a loop.
2. **Ordering**: no reordering of the volatile access with earlier/later memory operations in the way that would break hb. Everything written **before** a volatile write is visible to a thread that **reads that value** afterwards (piggybacking, Demo09 Part 1).
3. **Atomic reads and writes** of the variable itself, even for `long` and `double`.

It does **not** give:
- **Atomicity of compound actions**: `volatile int count; count++` is read-modify-write and loses updates (Demo08).
- **Mutual exclusion**: no thread is ever blocked.
- **Atomicity across several variables**: two volatile fields are not updated as a pair (Demo09 Part 3).

### 6.2 When volatile is the right tool
Use it when **all** are true: (a) the variable is read and written by different threads, (b) writes do not depend on the current value (or only ONE thread writes), (c) the variable is not part of an invariant with other variables.

| Use case | Example |
|---|---|
| **Status/stop flag** | `volatile boolean running` / `shutdownRequested` (Demo07, Assignment 3) |
| **One writer, many readers** | A single thread updates `volatile long lastHeartbeat` |
| **Publishing an immutable object** | `volatile Config current;` writers replace the whole object, readers take a consistent snapshot (Demo09 Part 2, Assignment 6) |
| **Safe hand-off with ordering** | Write data, then set `volatile boolean ready` (Demo09 Part 1) |
| **Double-checked locking** | The instance field MUST be volatile (Demo12) |
| **"Cheap read-write lock"** | Reads are lock-free volatile reads, writes are `synchronized` (Assignment 6) |

### 6.3 When volatile is NOT enough
- Counters, sums, `x = x + y` -> `AtomicInteger`/`LongAdder`/`synchronized`.
- Check-then-act (`if (x == null) x = create()`), "min/max" updates -> `synchronized`, `AtomicReference.compareAndSet`.
- Invariants over several fields (`low <= high`) -> `synchronized` or one immutable object.
- **Arrays**: `volatile int[] a` makes the *reference* volatile, NOT the elements. Use `AtomicIntegerArray`, `VarHandle`, or locks.
- A **volatile reference to a mutable object**: the reference is safe, the object's internal state is not.

### 6.4 volatile vs the "stale value" trap (Demo06 / Demo07)
```java
static boolean running = true;            // plain
while (running) { ... }                   // JIT may read 'running' once and loop forever
// another thread: running = false;       // may never be seen
```
Fix: `static volatile boolean running`. Also fixed by reading it through synchronized accessors or `AtomicBoolean`.
Subtle: the loop may appear to work if it contains another volatile access or a `synchronized`/I/O call (they act as barriers). That is luck, not a guarantee.

### 6.5 volatile and performance
A volatile read is nearly as cheap as a normal read on x86 (it prevents some optimizations). A volatile write is more expensive (a memory fence). Still far cheaper than a contended lock.

---

## 7. synchronized vs volatile vs Atomic vs Lock vs final

| | `synchronized` | `volatile` | `Atomic*` / `LongAdder` | `ReentrantLock` | `final` / immutable |
|---|---|---|---|---|---|
| Mutual exclusion | Yes | No | No (lock-free CAS) | Yes | n/a (nothing mutates) |
| Atomic compound actions | Yes (inside block) | **No** | Yes for the supported operations (`incrementAndGet`, `compareAndSet`, `updateAndGet`) | Yes | n/a |
| Visibility | Yes | Yes | Yes (volatile semantics) | Yes | Yes for final fields after construction |
| Ordering | Yes | Yes | Yes | Yes | Yes (freeze) |
| Can block threads | Yes | Never | No (spins/retries) | Yes | No |
| Works across several variables | Yes | No | No (one variable; use `AtomicReference` + immutable object) | Yes | Yes |
| tryLock / timeout / interruptible / fair | No | n/a | n/a | **Yes** | n/a |
| Multiple wait conditions | No (one wait set) | n/a | n/a | Yes (`Condition`) | n/a |
| Typical use | Protect an invariant / compound action | Flags, snapshots | Counters, sequence numbers, CAS updates | Advanced locking needs | Shared read-only data |

Decision guide:
1. Can the data be **immutable**? -> do that (no synchronization needed after safe publication).
2. A single flag/reference written by one thread or replaced wholesale? -> `volatile`.
3. A single counter/number with simple updates? -> `AtomicInteger`/`AtomicLong`, or `LongAdder` under heavy contention.
4. An invariant over several fields, or a check-then-act? -> `synchronized` (or `Lock`).
5. Need `tryLock`, timeouts, fairness, interruptibility, several conditions, read/write split? -> `java.util.concurrent.locks`.
6. A shared map/queue? -> `ConcurrentHashMap`, `BlockingQueue`, ... (section 11).

---

## 8. Safe publication and immutability

An object is **published** when it becomes reachable by another thread. **Safe publication** means the other thread is guaranteed to see the object's fully constructed state. Safe ways:

1. Initialize it in a **static initializer** (class loading is thread-safe).
2. Store the reference in a **volatile** field or an `AtomicReference`.
3. Store it in a **final** field of a properly constructed object.
4. Store it in a field guarded by a **lock** (and read it under the same lock).
5. Put it in a **thread-safe collection** / pass it through a `BlockingQueue`, `Future`, `Executor` (java.util.concurrent happens-before rules).
6. `Thread.start()` / `join()` edges.

Unsafe publication (plain field, no edge) can expose a **partially constructed** object or stale fields.

**Immutable objects** are always thread-safe: all fields `final`, class not extendable (or all methods final), no `this` escape from the constructor, mutable components defensively copied. `String`, boxed primitives, `java.time`, **records** (with immutable components), `List.of(...)` are immutable. Combine them with a volatile reference for cheap "snapshot" updates (Assignment 6).

**`this` escape:** never start a thread or register a listener from a constructor passing `this`; another thread could see the object before the constructor finishes.

---

## 9. Double-checked locking and singletons

Lazy initialization of a shared object (Demo12, Assignment 5):

```java
class LazySingleton {
    private static volatile LazySingleton instance;          // volatile is REQUIRED

    static LazySingleton getInstance() {
        LazySingleton local = instance;                      // 1 volatile read in the fast path
        if (local == null) {                                 // 1st check: no lock
            synchronized (LazySingleton.class) {
                local = instance;
                if (local == null) {                         // 2nd check: with lock
                    instance = local = new LazySingleton();
                }
            }
        }
        return local;
    }
}
```

**Why volatile?** `instance = new X()` is three steps: (1) allocate, (2) run the constructor, (3) assign the reference. Without volatile, steps 2 and 3 can be reordered, so another thread can pass the first (unlocked) check, see a **non-null reference to a half-constructed object**, and use it. Volatile forbids that reordering (the pre-Java-5 version of this idiom was broken).

| Variant | Lazy | Thread-safe | Cost / notes |
|---|---|---|---|
| Unsynchronized check-then-create | yes | **No** (several instances) | Broken (Demo12) |
| `static synchronized getInstance()` | yes | yes | Lock on every call; fine unless hot |
| Double-checked locking + volatile | yes | yes | Fast path = one volatile read |
| **Holder idiom** (`private static class Holder { static final X I = new X(); }`) | yes | yes | No explicit locking: class init is thread-safe and lazy. Usually the best choice |
| **Enum singleton** `enum S { INSTANCE }` | on first use | yes | Simplest, serialization- and reflection-safe |
| Eager `static final X I = new X()` | no | yes | Simple when creation is cheap |

---

## 10. Deadlock, livelock, starvation

**Deadlock**: threads wait for each other forever. All four conditions must hold (Coffman): mutual exclusion, hold and wait, no preemption, **circular wait**.

```java
// Thread 1: transfer(a, b)               // Thread 2: transfer(b, a)
synchronized (a) { synchronized (b) { } } // synchronized (b) { synchronized (a) { } }   -> DEADLOCK
```

Prevention:
1. **Global lock ordering** (break circular wait): always lock in the same order, e.g. by account id / `System.identityHashCode` (with a tie-break lock for equal hashes). Assignment 2, Demo11.
2. **Lock only one thing at a time** where possible (coarser lock, or lock-free design).
3. **`tryLock` with timeout** (`ReentrantLock`): back off and retry, or fail.
4. **Do not call foreign code while holding a lock** (open calls).
5. Prefer higher-level utilities (`ConcurrentHashMap`, queues) to hand-written multi-lock code.

Detection: `jstack <pid>` / `jcmd <pid> Thread.print` / `kill -3 <pid>` print **"Found one Java-level deadlock"**; programmatically `ThreadMXBean.findDeadlockedThreads()` (Demo11).

**Livelock**: threads keep reacting to each other and make no progress (two people stepping aside in a corridor). **Starvation**: a thread never gets the lock/CPU (unfair locks, low priority). Fair locks (`new ReentrantLock(true)`) reduce starvation at a throughput cost; `synchronized` is not fair.

---

## 11. Thread-safe collections and compound actions

A thread-safe collection makes **each method call** safe. It does not make a **sequence of calls** safe (Demo14).

| Need | Use | Notes |
|---|---|---|
| Map | `ConcurrentHashMap` | `putIfAbsent`, `computeIfAbsent`, `merge`, `compute` are atomic. Iterators are weakly consistent (no `ConcurrentModificationException`). No null keys/values. |
| List with rare writes | `CopyOnWriteArrayList` | Each write copies the array; iteration is a snapshot. |
| Queue | `ConcurrentLinkedQueue`, `ArrayBlockingQueue`, `LinkedBlockingQueue` | Blocking queues replace hand-written wait/notify buffers. |
| Wrap a normal collection | `Collections.synchronizedList/Map/Set` | You must `synchronized (coll) { ... }` around **iteration** and any **check-then-act**. |
| Legacy | `Vector`, `Hashtable` | Synchronized methods, same compound-action problem. Prefer the above. |

Check-then-act fix options (Demo14): hold ONE lock around the whole compound action, or use the atomic method (`computeIfAbsent`).

---

## 12. Beyond synchronized and volatile

- **`java.util.concurrent.atomic`**: `AtomicInteger/Long/Boolean/Reference`, `AtomicIntegerArray`, `LongAdder/LongAccumulator` (better under heavy write contention; `sum()` is not an atomic snapshot). Implemented with CAS (compare-and-set): read, compute, `compareAndSet`, retry on failure.
- **`ReentrantLock`**: `lock()` / `unlock()` **always in `finally`**, `tryLock()`, `tryLock(timeout)`, `lockInterruptibly()`, fairness, `newCondition()` (several wait sets).
- **`ReentrantReadWriteLock` / `StampedLock`**: many readers or one writer; `StampedLock` adds optimistic reads (careful: not reentrant).
- **`VarHandle`** (Java 9+): fine-grained memory-ordering access modes (`getAcquire`, `setRelease`, `compareAndSet`); replaces `Unsafe`. Advanced.
- **Coordination utilities**: `CountDownLatch`, `CyclicBarrier`, `Semaphore`, `Phaser`, `Exchanger`, `CompletableFuture`.
- **Thread confinement**: `ThreadLocal`, local variables, one thread owns the data (actor/queue style) -> no sharing, no locking.
- **Virtual threads (Java 21+)**: blocking inside a `synchronized` block used to **pin** the carrier (platform) thread, reducing scalability. JDK 24 (JEP 491) removed most of this pinning; on JDK 21-23 prefer `ReentrantLock` for long blocking sections in virtual-thread-heavy code.
- **Spring**: singleton beans are shared by all request threads -> keep them stateless or immutable; avoid mutable instance fields in controllers/services, or guard them properly.

---

## 13. Debugging and testing concurrent code

- **You cannot prove thread safety by testing.** A passing test only shows the bug did not occur this time. Use: careful design (immutability, confinement), code review against the rules above, stress tests, and tools.
- **Stress tests**: many threads, a start gate (`CountDownLatch`) so they begin together, many iterations, check an invariant at the end (`ThreadUtil.runInParallel`).
- **Widen the race window** (`Thread.yield()`, tiny sleeps) in tests/demos to make rare interleavings likely. The assignment tests use behavioural tricks: e.g. the test **holds an object's monitor** and checks whether your method blocks (proves which lock you use), or holds the lower-id lock and probes whether you hold the higher-id lock (proves lock ordering).
- **Tools**: `jstack` / `jcmd Thread.print` (thread states: RUNNABLE, BLOCKED = waiting for a monitor, WAITING/TIMED_WAITING), VisualVM / JConsole (deadlock detection), **JCStress** (OpenJDK harness for memory-model tests), ThreadSanitizer-style analyzers, IntelliJ's concurrency inspections ("synchronization on a non-final field", "unsynchronized access to guarded field").
- **Annotations as documentation**: `@GuardedBy("lock")`, `@ThreadSafe`, `@Immutable`, `@NotThreadSafe` (JSR-305 / Checker Framework / SpotBugs) record which lock guards which field.
- **Java thread states**: NEW, RUNNABLE, BLOCKED (waiting to enter a monitor), WAITING (`wait()`, `join()`, `park`), TIMED_WAITING (`sleep`, timed `wait`), TERMINATED.

---

## 14. Common mistakes

1. Thinking `volatile` makes `count++` safe (it is read-modify-write).
2. Synchronizing writers but not readers (reader has no happens-before edge).
3. Using **different locks** for the same data (different instances, or `this` in one place and a private lock in another).
4. Locking on `String` literals, boxed `Integer`s, non-final fields, or a field that is reassigned (`synchronized (counter) { counter++; }`).
5. `synchronized` on a `static` method and expecting it to exclude instance methods (different locks).
6. Checking a condition with `if` instead of `while` around `wait()`; calling `wait/notify` without owning the monitor.
7. Calling `notify()` where `notifyAll()` is required (lost wakeups).
8. Holding a lock while calling alien/overridable code or doing I/O (deadlock risk, poor scalability).
9. Inconsistent lock ordering (deadlock).
10. Double-checked locking **without** `volatile`.
11. Assuming a thread-safe collection makes compound actions safe (`containsKey` then `put`, iteration without a lock).
12. `volatile` array expecting volatile elements; `volatile` reference to a mutable object expecting thread-safe contents.
13. Forgetting `unlock()` in `finally` with explicit locks.
14. Escaping `this` from a constructor (starting a thread, registering a listener).
15. Relying on `Thread.sleep` to "wait until the other thread is done" instead of `join`, latches or futures.
16. Making everything `synchronized` "just in case": slow, can deadlock, and still not correct if the lock is wrong.
17. Trusting a demo that "worked once"; concurrency bugs are probabilistic.
18. Swallowing `InterruptedException` (`catch (InterruptedException e) {}`): restore the flag or propagate.

---

## 15. Interview questions

1. What problems do `synchronized` and `volatile` each solve? (atomicity / visibility / ordering)
2. Difference between `synchronized` and `volatile`? Can `volatile` replace `synchronized`?
3. Is `i++` atomic? Is it atomic on a `volatile int`? Why not? How do you fix it?
4. What lock does a synchronized instance method / static method / block use?
5. Can two threads execute two different synchronized methods of the same object at the same time? (No, same monitor.) A static and an instance synchronized method? (Yes.)
6. What is a monitor / intrinsic lock? What is reentrancy and why is it needed?
7. What does happens-before mean? Name five happens-before rules.
8. What does `synchronized` guarantee besides mutual exclusion? (visibility, ordering)
9. Why must a variable that is read in a loop and written by another thread be `volatile`? What can the JIT do otherwise?
10. Why does double-checked locking need `volatile`? What goes wrong without it?
11. Compare lazy singleton approaches (synchronized method, DCL, holder idiom, enum).
12. `wait()` vs `sleep()`: which releases the lock? Why call `wait()` in a loop? `notify()` vs `notifyAll()`?
13. What causes a deadlock? How do you prevent and detect it?
14. Why shouldn't you lock on a `String` literal or an `Integer`?
15. `synchronizedMap` vs `ConcurrentHashMap`: differences? Is `if (!map.containsKey(k)) map.put(k, v)` safe on a synchronizedMap?
16. What is a data race vs a race condition?
17. What is safe publication? Name ways to achieve it.
18. Why are immutable objects thread-safe? What does `final` guarantee in the JMM?
19. `synchronized` vs `ReentrantLock`: when do you need the latter?
20. `AtomicInteger` vs `volatile int` vs `synchronized`: when to use which? What is CAS?
21. Is reading a `long` atomic? What changes with `volatile`?
22. Does `volatile` on an array make its elements volatile?
23. What happens to virtual threads that block inside `synchronized`? (pinning, JDK 21-23; improved in JDK 24)
24. How would you test concurrent code? Why can't tests prove correctness?
25. Explain what happens-before gives you when you write a plain field and then a volatile flag.

---

## 16. `learn/` folder: demo guide

Run the `main` method of each class. Suggested order: 01 -> 15.

| Demo | Shows | Expected / key takeaway |
|---|---|---|
| `ThreadUtil` | Helper: `runInParallel` (all threads start together via latches), `timeMillis`, `sleep`, `section` | Not a demo. Latches also provide happens-before, so reading results after `runInParallel` is safe |
| `Demo01_RaceCondition` | `count++` on a shared int. Part 1 plain, Part 2 widened read/write window | Part 1: `lost > 0` on multi-core machines (may be 0 on one core). Part 2: large loss on any machine. `count++` = read, add, write |
| `Demo02_SynchronizedMethod` | Synchronized instance method, static method (class lock), `synchronized(this)` block | All totals exact. Static state needs a static lock |
| `Demo03_SynchronizedBlock` | Small critical section with a private lock; two locks for two independent counters; list of bad lock objects | Totals exact. Prefer private final lock objects; keep the guarded part tiny |
| `Demo04_InstanceVsClassLock` | Four timing experiments (300 ms tasks) | A ~300 ms, B ~600 ms, C ~600 ms, D ~300 ms: lock identity decides concurrency |
| `Demo05_Reentrancy` | `holdsLock`, nested calls, recursion, override + `super` | Everything completes; lock is per-thread and released when the hold count reaches 0 |
| `Demo06_VisibilityProblem` | Plain `boolean` stop flag | Prints "BUG: worker never saw the update" (reliably on HotSpot). Daemon thread so JVM exits |
| `Demo07_VolatileVisibility` | Same program with `volatile`; also synchronized accessors and `AtomicBoolean` | Workers stop within ~half a second |
| `Demo08_VolatileNotAtomic` | `volatile int` ++ (plain and widened) vs `synchronized` vs `AtomicInteger` | volatile loses updates; the other two are exact |
| `Demo09_VolatilePublication` | (1) data + volatile flag, (2) volatile immutable snapshot, (3) two volatile fields | (1) 100% correct, (2) 0 inconsistent snapshots, (3) torn reads > 0: volatile is per variable |
| `Demo10_WaitNotify` | `IllegalMonitorStateException`; bounded buffer with `wait/notifyAll` | All 20 items consumed in order. `while` loop around `wait()` |
| `Demo11_Deadlock` | Opposite lock order deadlocks; `ThreadMXBean` detection; fixed with same lock order | "Deadlock detected between 2 threads", then "both finished? true" |
| `Demo12_SingletonAndDoubleCheckedLocking` | Broken, synchronized, DCL+volatile, holder, enum | Broken shows many instances; the others exactly 1 |
| `Demo13_CountersCompared` | synchronized, ReentrantLock, AtomicInteger, LongAdder, volatile | First four exact; volatile wrong. Atomic/LongAdder usually fastest; timings vary |
| `Demo14_SynchronizedCollections` | Iterating a `synchronizedList` while modified; check-then-act on `synchronizedMap` | `ConcurrentModificationException` without lock, none with it; value created several times unless one lock / `computeIfAbsent` |
| `Demo15_HappensBefore` | Plain fields made visible by `start`, `join`, `Future.get`, `CountDownLatch`, `final` | All values as guaranteed, with NO volatile |

---

## 17. `assignments/` folder: assignment guide

Classes with `TODO` stubs are in `src/main/.../assignments/`; the checks are in `src/test/.../assignments/`. All tests are red until you implement the stubs. Each test class documents what it verifies, and several use **behavioural checks** (holding a monitor, lock-ordering probe) so wrong lock choices are caught even on a single-core machine.

| Assignment | Class(es) to complete | Skills | Test class |
|---|---|---|---|
| 1 | `SafeCounter`, `LockedCounter` | Synchronized methods (lock = `this`) vs synchronized blocks on a private lock; atomic `addAndGet`; synchronized `get` | `Assignment01_CountersTest` |
| 2 | `Account`, `Bank.transfer` | Thread-safe account; atomic two-account transfer; **lock ordering by id** to avoid deadlock; money conservation | `Assignment02_BankTest` |
| 3 | `StoppableWorker` | `volatile` stop flag and volatile single-writer counter; atomic start check; `awaitTermination` | `Assignment03_StoppableWorkerTest` |
| 4 | `BoundedBuffer<T>` | `wait/notifyAll` in `while` loops; blocking put/take; FIFO; validation | `Assignment04_BoundedBufferTest` |
| 5 | `LazySingleton`, `HolderSingleton` | Double-checked locking + volatile; holder idiom; exactly-once construction | `Assignment05_SingletonsTest` |
| 6 | `ConfigHolder` (+ `Settings`) | Volatile immutable snapshot with lock-free reads and synchronized writers; atomic `update(fn)`; version counter | `Assignment06_ConfigHolderTest` |
| 7 | `Assignment07_PredictAndExplain` | Eight written questions: predict, name the missing guarantee (atomicity/visibility/ordering), choose the right tool | none (self-check against these notes) |

Working method:
1. Run an assignment's test class: it fails with `UnsupportedOperationException`.
2. Implement the stub following the Javadoc. Read the test's failure message: it tells you which guarantee is missing.
3. Re-run several times: concurrency tests should pass **every** time.
4. Break your solution on purpose (use a plain flag, lock the wrong object, reverse the lock order) and watch the matching test fail: that is how you learn what each rule protects.
5. Answer Assignment 7 in the comments and compare with sections 1-10 of this README.

Hints:
- Assignment 1: `increment()` and `get()` must use the SAME lock; the `SafeCounter` test locks the counter object itself.
- Assignment 2: `Account` methods are `synchronized` (lock = account). In `transfer`, pick `first = lower id`, `second = higher id`, then `synchronized (first) { synchronized (second) { ... } }`.
- Assignment 3: `private volatile boolean running; private volatile long iterations;` `start()` must be `synchronized` to make the "already running?" check and the set atomic.
- Assignment 4: one lock (`this`), `while (full) wait();` / `while (empty) wait();`, `notifyAll()` after each change.
- Assignment 5: copy the shape from `Demo12`'s `DoubleCheckedSingleton` / `HolderSingleton`, but write it yourself and add a comment why volatile is needed.
- Assignment 6: writers `synchronized`, readers plain volatile reads; `version++` is safe because only one writer runs at a time (it is still a volatile read-modify-write, made safe by the writer lock).

---

## 18. Quick reference

```java
// 1. Atomic compound action, one invariant -> synchronized
class Counter {
    private int count;                                   // guarded by this
    synchronized void increment() { count++; }
    synchronized int get() { return count; }             // reads synchronized too
}

// 2. Private lock object + small critical section
private final Object lock = new Object();
void add(int n) {
    long square = (long) n * n;                          // work outside the lock
    synchronized (lock) { total += square; }
}

// 3. Stop flag / status -> volatile
private volatile boolean running = true;
void run()  { while (running) { work(); } }
void stop() { running = false; }

// 4. Immutable snapshot + volatile (cheap reads), synchronized writers
private volatile Settings current;
Settings read() { return current; }
synchronized void update(UnaryOperator<Settings> f) { current = f.apply(current); }

// 5. Guarded block
synchronized void await() throws InterruptedException {
    while (!ready) wait();                               // WHILE, never if
}
synchronized void signal() { ready = true; notifyAll(); }

// 6. Lazy singleton, DCL (volatile!) or holder idiom
private static volatile Foo instance;
private static class Holder { static final Foo INSTANCE = new Foo(); }

// 7. Lock ordering
Object first = a.id < b.id ? a : b, second = first == a ? b : a;
synchronized (first) { synchronized (second) { ... } }

// 8. Counters
AtomicInteger n = new AtomicInteger();  n.incrementAndGet();
LongAdder hits = new LongAdder();       hits.increment();   hits.sum();

// 9. Explicit lock
lock.lock();
try { ... } finally { lock.unlock(); }                   // ALWAYS in finally
```

Cheat sheet:
- `synchronized` = atomicity + visibility + ordering, **same lock on every access**.
- `volatile` = visibility + ordering for ONE variable, **no atomicity**.
- `x++`, check-then-act, multi-field invariants -> need a lock or an atomic.
- `wait()` in a `while`; locks in a global order; never lock on Strings/boxed values/non-final fields.
- Immutable + safe publication beats clever locking.

Next topics: `java.util.concurrent` locks and atomics in depth, executors and `CompletableFuture`, `ConcurrentHashMap` internals, virtual threads, and the Java Memory Model with JCStress.
