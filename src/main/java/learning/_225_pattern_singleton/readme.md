# 225 – Singleton pattern

Complete learning notes. Read this README top to bottom, run the demos in `learn/`, then finish the stubs in `assignment/`.

## Folder structure

```
225-pattern-singleton/
├── README.md                          <- these notes
├── run.sh                             <- compile + run helper
├── learn/                             <- demo classes (run these)
│   ├── Demo01_EagerSingleton.java
│   ├── Demo02_LazyNotThreadSafe.java
│   ├── Demo03_ThreadSafeLazy.java
│   ├── Demo04_EnumSingleton.java
│   ├── Demo05_BreaksAndDefenses.java
│   └── Demo06_CommonMistakes.java
└── assignment/                        <- stubs with TODOs (you implement)
    ├── Assignment01_EagerSingleton.java
    ├── Assignment02_LazyHolder.java
    ├── Assignment03_DoubleChecked.java
    ├── Assignment04_EnumSingleton.java
    ├── Assignment05_SerializationSafe.java
    └── Assignment06_Defenses.java
```

How to run (Java 21):

```
./run.sh learn Demo01_EagerSingleton
./run.sh assignment Assignment01_EagerSingleton
```

The concurrency topic (`_063_synchronized_and_volatile`, `Demo12_SingletonAndDoubleCheckedLocking`) shows the same lazy forms under a wider race. This folder is the design-pattern view: how to write one instance, how it breaks, and when to refuse the pattern.

---

## Table of contents

1. What problem it solves
2. The shape of the pattern
3. Eager initialization
4. Lazy initialization and the race
5. synchronized getInstance
6. Double-checked locking
7. Holder idiom
8. Enum singleton
9. How a singleton is broken
10. When not to use it
11. Interview questions
12. Learn-folder class guide
13. Assignment-folder class guide
14. Quick reference

---

## 1. What problem it solves

Some objects should exist once in a JVM: a configuration loaded from disk, a connection pool, a registry of handlers. If every caller writes `new`, you get many copies, duplicated work, and state that drifts apart.

Singleton answers that with a rule: **the class controls its own construction, and it hands out the same instance every time.**

Identity is reference equality (`==`), not `equals`. Two calls must return the identical object.

---

## 2. The shape of the pattern

Four pieces, in every non-enum form:

| Piece | Why |
|---|---|
| `private` constructor | Callers cannot write `new` |
| `private static` instance field | The one object, held by the class |
| `public static getInstance()` | The only door |
| No `public` constructor, no `clone`, no extra factory | Every extra door is a second instance |

```java
public final class AppSettings {
    private static final AppSettings INSTANCE = new AppSettings();
    private AppSettings() {}
    public static AppSettings getInstance() { return INSTANCE; }
}
```

`final` on the class stops a subclass from adding another constructor. `final` on the field stops a same-package class from swapping the instance.

A class with only static methods (`Math`) is not a singleton. It has no instance. Prefer that when there is no state to share.

---

## 3. Eager initialization

```java
private static final EagerConfig INSTANCE = new EagerConfig();
```

The JVM creates `INSTANCE` while initializing the class, before any thread can see it. Class initialization is synchronized by the JVM, so this form is thread-safe with no lock in your code.

The object is created the first time the class is used, even if the caller only needed a different static method. That is fine when the object is cheap and always needed. It is wasteful when construction is heavy and might never be called.

See `Demo01_EagerSingleton`.

---

## 4. Lazy initialization and the race

Lazy means "create it on the first `getInstance()`". The obvious code is wrong as soon as two threads call it:

```java
if (instance == null) {          // both threads see null
    instance = new Cache();      // both construct
}
return instance;
```

This is a check-then-act race. You can end up with two objects, and callers that already received the first one never see the second. `Demo02_LazyNotThreadSafe` forces that window open so the extra instances show up every run.

---

## 5. synchronized getInstance

```java
public static synchronized Cache getInstance() {
    if (instance == null) instance = new Cache();
    return instance;
}
```

The lock makes the check and the construction one atomic step. It is correct. The cost is that **every** call takes the lock, including the millions of calls after the object already exists. Fine for rare calls. Wrong for a hot path.

---

## 6. Double-checked locking

Lock only while creating. After that, read the field with no lock:

```java
private static volatile Cache instance;

public static Cache getInstance() {
    Cache local = instance;                  // one volatile read
    if (local == null) {
        synchronized (Cache.class) {
            local = instance;
            if (local == null) {
                instance = local = new Cache();
            }
        }
    }
    return local;
}
```

`volatile` is required. `instance = new Cache()` is three steps: allocate, run the constructor, publish the reference. Without `volatile`, a thread may see a non-null reference **before** the constructor finishes, and use a half-built object. `volatile` also stops a thread from caching a stale null forever.

The local variable keeps the fast path to a single volatile read.

Do not "optimize" this by dropping `volatile`. Do not roll your own variant. If you do not need lazy creation, use eager initialization or the holder idiom instead.

---

## 7. Holder idiom

```java
public final class ConnectionPool {
    private ConnectionPool() {}

    private static class Holder {
        static final ConnectionPool INSTANCE = new ConnectionPool();
    }

    public static ConnectionPool getInstance() {
        return Holder.INSTANCE;
    }
}
```

`Holder` is not loaded until `getInstance()` touches it. The JVM initializes that class exactly once, under its own lock, so this is lazy and thread-safe with no `synchronized` in your method. This is the usual choice when you want a class singleton and you do not want to write locking code.

See `Demo03_ThreadSafeLazy`.

---

## 8. Enum singleton

```java
public enum Registry {
    INSTANCE;

    public void register(String name) { /* ... */ }
}
```

An enum constant is created once by the JVM. Callers use `Registry.INSTANCE`. There is no `public` constructor to call.

This is the form Joshua Bloch recommends in *Effective Java*. It stays one instance across serialization, and `Constructor.newInstance` refuses to create another enum constant. The other forms need extra defense code for those two attacks. The enum form does not.

Use a class singleton only when you must extend a class (an enum can implement interfaces, but it cannot extend a class).

See `Demo04_EnumSingleton`.

---

## 9. How a singleton is broken

A private constructor stops normal `new`. It does not stop the JVM's other ways to create objects.

| Attack | What happens | Defense |
|---|---|---|
| Reflection | `setAccessible(true)` then `newInstance()` calls the constructor again | Throw from the constructor if the instance already exists. Enum: the JVM rejects reflective enum creation |
| Serialization | `ObjectInputStream` builds an object **without** calling your constructor | `readResolve()` returns the canonical instance. Enum: serialization is special-cased and returns the same constant |
| `clone` | `Object.clone()` copies the object without calling the constructor | Do not implement `Cloneable`. Override `clone` to throw `CloneNotSupportedException` |
| Multiple class loaders | Each loader has its own copy of the class, so each has its own static field | One instance **per class loader**, not per JVM. App servers and plugin loaders do this. There is no code trick inside the class that fixes a second loader |

A constructor guard does **not** stop serialization or cloning, because those paths never call the constructor. `Demo05_BreaksAndDefenses` runs each case.

`readResolve` belongs in the class:

```java
private Object readResolve() {
    return INSTANCE;
}
```

The stream still builds a temporary object, then `readResolve` replaces it with the real one. Callers of `readObject` never see the temporary.

---

## 10. When not to use it

Singleton is global mutable state with a fancy name. That has a cost.

- **Tests.** A singleton survives from test to test. Order starts to matter, and you cannot pass a fake without a seam (`setInstance` for tests, which is itself a hole).
- **Two configurations.** One instance cannot be "prod" and "staging" in the same JVM. Tests and tools often need that.
- **Hidden dependency.** `OrderService` that calls `Database.getInstance()` inside a method does not show, in its constructor, that it needs a database.
- **You only needed functions.** No state → static methods, not a singleton.

Prefer passing the object in (constructor injection). A Spring bean with the default singleton scope is one instance **per container**, created and wired by the container, replaceable in tests. That is the same lifetime goal without a hand-written `getInstance()`.

Reach for a handwritten singleton only for a true process-wide resource with no need to substitute it: a logger facade's binding, an enum of constants, a registry the JDK itself uses (`java.lang.Runtime`).

---

## 11. Interview questions

1. What makes a class a singleton, and why is `==` the check that matters?
2. Why is a `private` constructor not enough on its own?
3. Eager vs lazy: when is eager the better default?
4. Why can unsynchronized lazy initialization create two instances?
5. What does `synchronized` on `getInstance` guarantee, and what does it cost after the object exists?
6. Why must the field be `volatile` in double-checked locking? What can a reader observe if it is not?
7. How does the holder idiom give lazy initialization without a lock in `getInstance`?
8. Why is an enum the preferred singleton in Java?
9. How do reflection, serialization, and `clone` each bypass a private constructor?
10. Why doesn't a constructor guard stop a serialized copy?
11. What does `readResolve` return, and when does the JVM call it?
12. Why can two singletons exist in one JVM if two class loaders load the class?
13. How is a Spring singleton different from a handwritten one?
14. When would you use a static utility class instead?

---

## 12. Learn-folder class guide

| Class | What it teaches | Key takeaway |
|---|---|---|
| `Demo01_EagerSingleton` | Static final instance, class-init timing, `==` | Eager is thread-safe because the JVM initializes the class once |
| `Demo02_LazyNotThreadSafe` | Check-then-act with the window forced open | Eight threads, eight instances. The pattern is broken, not "usually fine" |
| `Demo03_ThreadSafeLazy` | `synchronized` method, volatile DCL, holder idiom | All three stay at one instance. Prefer holder over hand-written DCL |
| `Demo04_EnumSingleton` | Enum constant, shared mutable state, serialization | `valueOf` and a serialize/deserialize round trip are still `==` |
| `Demo05_BreaksAndDefenses` | Reflection, constructor guard, serialization, `readResolve`, clone, enum | Each bypass needs its own defense. Enum covers reflection and serialization |
| `Demo06_CommonMistakes` | `new` on every call, public constructor, non-final field, shared mutation | A singleton that leaks a second door is just a global |

Suggested order: 01 → 02 → 03 → 04 → 05 → 06.

---

## 13. Assignment-folder class guide

| Assignment | Skills | What to implement |
|---|---|---|
| `Assignment01_EagerSingleton` | Eager form | `private static final` instance, private constructor, `getInstance` |
| `Assignment02_LazyHolder` | Holder idiom | Nested `Holder` class, `getInstance` returns `Holder.INSTANCE` |
| `Assignment03_DoubleChecked` | DCL + `volatile` | Volatile field, local variable, lock only around creation, second null check |
| `Assignment04_EnumSingleton` | Enum constant | `register` / `names` on `Registry.INSTANCE` so state lives on the one constant |
| `Assignment05_SerializationSafe` | `readResolve` | Round-tripping `Snapshot.INSTANCE` through a byte stream stays `==` |
| `Assignment06_Defenses` | Constructor guard, `clone` | Second reflective construction throws; `clone` throws `CloneNotSupportedException` |

Each stub's Javadoc states the task and the expected output. The files compile as given. `main` fails at runtime until you replace the `UnsupportedOperationException("TODO")` bodies (Assignment 06 fails until the constructor guard exists).

Working method:

1. Read the Javadoc, write the method, run `./run.sh assignment AssignmentXX_...`.
2. Compare with the expected output in the comments.
3. Add one extra check of your own (call `getInstance` from two places, or mutate state and read it back from the other reference).

---

## 14. Quick reference

```java
// Eager. Thread-safe. Not lazy.
public final class AppSettings {
    private static final AppSettings INSTANCE = new AppSettings();
    private AppSettings() {}
    public static AppSettings getInstance() { return INSTANCE; }
}

// Lazy. Thread-safe. No lock on the read path.
public final class ConnectionPool {
    private ConnectionPool() {}
    private static class Holder {
        static final ConnectionPool INSTANCE = new ConnectionPool();
    }
    public static ConnectionPool getInstance() { return Holder.INSTANCE; }
}

// Preferred when you can use an enum.
public enum Registry { INSTANCE; }

// Serialization defense for a class singleton (enum does not need this).
private Object readResolve() { return INSTANCE; }

// NEVER
public static Cache getInstance() { return new Cache(); }     // a new object every call
if (instance == null) instance = new Cache();                 // race
private static Cache instance;                                 // DCL without volatile
public Cache() {}                                              // anyone can call new
```
