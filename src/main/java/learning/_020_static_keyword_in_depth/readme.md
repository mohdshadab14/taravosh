# 020 – Static Keyword in Depth

Complete learning notes. Read this README, run the demos in `learn/`, then finish the stubs in `assignment/`.

## Folder structure

```
020-static-keyword-in-depth/
├── readme.md
├── run.sh
├── learn/
│   ├── Demo01_ClassVsInstance.java
│   ├── Demo02_StaticMethodsAndUtilities.java
│   ├── Demo03_StaticFields.java
│   ├── Demo04_InitializationOrder.java
│   ├── Demo05_StaticNestedTypes.java
│   └── Demo06_CommonMistakes.java
└── assignment/
    ├── Assignment01_VisitCounter.java
    ├── Assignment02_MathUtility.java
    ├── Assignment03_Configuration.java
    ├── Assignment04_InitializationOrder.java
    ├── Assignment05_StaticNestedCache.java
    └── Assignment06_PredictAndExplain.java
```

How to run (Java 17+):

```sh
./run.sh learn Demo01_ClassVsInstance
./run.sh assignment Assignment01_VisitCounter
```

---

## 1. What `static` means

`static` is a class-level feature. A static field or method belongs to the class, not to an individual object. Instance fields and methods belong to objects and require an object to use.

```java
class Counter {
    int instanceCount;       // one copy per object
    static int totalCount;   // one shared copy per class

    void addInstance() { instanceCount++; }
    static void addTotal() { totalCount++; }
}
```

One class has one copy of each static field in a JVM (unless multiple class loaders are involved). Static state survives as long as the class remains loaded.

## 2. Static fields and constants

```java
static final double PI = 3.141592653589793;
static int nextId;
```

- `static final` primitive/reference values are conventional constants.
- Public constants use `UPPER_SNAKE_CASE`.
- Mutable public static fields are usually a design smell.
- Static fields are shared by every instance and every thread.

## 3. Static methods

Static methods are called through the class name:

```java
Math.max(10, 20);
Collections.sort(list);
Integer.parseInt("42");
```

A static method cannot directly use instance fields or call instance methods. It cannot use `this` or `super`. Good uses include pure utilities, factories, and operations that do not depend on object state.

## 4. Static blocks

A static block executes once when the class is initialized:

```java
class Configuration {
    static final Map<String, String> VALUES;

    static {
        VALUES = new HashMap<>();
        VALUES.put("mode", "test");
    }
}
```

Use static blocks for complex static initialization or validation. Exceptions during initialization can be wrapped in `ExceptionInInitializerError`.

## 5. Initialization order

For one class, initialization occurs as follows:

1. Static fields and static blocks, top to bottom.
2. Instance fields and instance initializer blocks, top to bottom.
3. Constructor body.

For inheritance, superclass initialization occurs before subclass initialization, and superclass instance construction occurs before subclass instance construction.

```java
class Parent {
    static { System.out.println("Parent static"); }
    { System.out.println("Parent instance"); }
    Parent() { System.out.println("Parent constructor"); }
}

class Child extends Parent {
    static { System.out.println("Child static"); }
    { System.out.println("Child instance"); }
    Child() { System.out.println("Child constructor"); }
}
```

## 6. Static nested types

A static nested class does not require an outer object:

```java
class Outer {
    static class Builder {
        String name;
    }
}

Outer.Builder builder = new Outer.Builder();
```

It can access static members of the outer class. It cannot access instance members without an explicit outer object. Static nested types are useful for implementations and builders.

## 7. Static imports

```java
import static java.lang.Math.PI;
import static java.lang.Math.sqrt;

double x = PI * sqrt(25);
```

Use static imports sparingly. Ambiguous or overly broad imports obscure ownership and make code harder to read.

## 8. Static in inheritance

Static methods are inherited but resolved by the declared type; they are hidden, not polymorphically overridden.

```java
class Parent { static void who() { System.out.println("Parent"); } }
class Child extends Parent { static void who() { System.out.println("Child"); } }

Parent p = new Child();
p.who(); // Parent
```

Avoid hiding static methods with the same signature because it is confusing. Static methods cannot be instance-overridden.

## 9. Thread safety

Static mutable fields are shared by all threads. `count++` is not atomic. Use `synchronized`, `AtomicInteger`, or immutable objects.

```java
static final AtomicInteger COUNT = new AtomicInteger();
COUNT.incrementAndGet();
```

## 10. Common mistakes

1. Calling static methods through instances.
2. Treating static fields as instance state.
3. Using mutable public static fields.
4. A static method directly using `this`, instance fields, or instance methods.
5. Assuming static fields initialize in a thread-safe singleton form makes mutable state thread-safe.
6. Hiding static methods and invoking through variables or subclasses.
7. Doing external I/O inside static initialization.
8. Forgetting static state survives between tests.
9. Using static methods for behavior that varies by subclass.
10. Creating utilities that can be instantiated or contain mutable static state.

## 11. Interview questions

1. What belongs to a class instead of an object?
2. Can a static method access instance variables? Why not directly?
3. Can static methods be overridden? Explain hiding.
4. In what order do static fields, static blocks, instance fields, and constructors run?
5. Why are static fields initialized once per class loader?
6. What is a static nested class?
7. Why is `main` static?
8. How are interface fields declared by default?
9. How do you make shared static state thread-safe?
10. Why make utility classes non-instantiable?

## 12. Learn-folder class guide

| Class | Teaches | Takeaway |
|---|---|---|
| `Demo01_ClassVsInstance` | shared and per-object fields | Static does not belong to objects |
| `Demo02_StaticMethodsAndUtilities` | static utility/factory patterns | Use static for class-level operations |
| `Demo03_StaticFields` | constants and counters | Mutable static state is shared |
| `Demo04_InitializationOrder` | fields and blocks | Static then instance |
| `Demo05_StaticNestedTypes` | nested builder | No outer instance required |
| `Demo06_CommonMistakes` | hiding and static usage | Avoid misleading static usage |

## 13. Assignment-folder class guide

| Assignment | Skills | What to implement |
|---|---|---|
| `Assignment01_VisitCounter` | static fields | track and reset visits |
| `Assignment02_MathUtility` | static methods | conversion and range checks |
| `Assignment03_Configuration` | static block | load and validate settings |
| `Assignment04_InitializationOrder` | initialization order | record lifecycle events |
| `Assignment05_StaticNestedCache` | static nested class | key/value cache |
| `Assignment06_PredictAndExplain` | static hiding/order | written predictions |

## 14. Quick reference

```java
static int count;                 // shared class field
static final int LIMIT = 100;     // class constant
static void reset() { count = 0; } // class method
static { /* once when class initializes */ }
static class Builder { }          // no outer instance required

static void bad() { instanceMethod(); } // does not compile
```
