# 090 – JUnit 5 Fundamentals

Complete learning notes for unit testing in Java with JUnit 5 (Jupiter). Read this README, run the demo classes in `learn/`, then complete the exercises in `assignments/`.

## Folder structure

Standard Maven / Spring Boot convention: **classes under test in `src/main`**, **JUnit tests in `src/test`**, with the same topic folder (and the same `learn` / `assignments` sub-folders) in both. Packages are identical in both roots, so tests can also see package-private members.

```
taravosh/
└── src/
    ├── main/java/learning/_090_junit5_fundamentals/          <- CLASSES ONLY (production code)
    │   ├── README.md                                            these notes (full documentation)
    │   ├── learn/                                               classes used by the demos
    │   │   ├── Calculator.java
    │   │   ├── StringUtils.java
    │   │   ├── BankAccount.java  (+ InsufficientFundsException.java)
    │   │   ├── Grade.java                                       (enum)
    │   │   ├── SimpleStack.java
    │   │   └── SlowTask.java
    │   └── assignments/                                         classes used by the assignments
    │       ├── PasswordValidator.java                           (implemented - you TEST it)
    │       ├── TemperatureConverter.java                        (implemented - you TEST it)
    │       ├── ShoppingCart.java                                (implemented - you TEST it)
    │       ├── FizzBuzz.java                                    (implemented - you TEST it)
    │       ├── DateUtils.java, WordCounter.java                 (implemented - you TEST them)
    │       └── RomanNumeralConverter.java                       (NOT implemented - you CODE it, TDD)
    │
    └── test/
        ├── java/learning/_090_junit5_fundamentals/           <- JUNIT: demos and assignment stubs
        │   ├── learn/                                           DEMOS: everything demonstrated (all green)
        │   │   ├── Lesson01_FirstTest.java
        │   │   ├── Lesson02_AssertionsTest.java
        │   │   ├── Lesson03_LifecycleTest.java
        │   │   ├── Lesson03b_PerClassLifecycleTest.java
        │   │   ├── Lesson04_DisplayNameAndOrderTest.java
        │   │   ├── Lesson05_ConditionsAndAssumptionsTest.java
        │   │   ├── Lesson06_ParameterizedTest.java
        │   │   ├── Lesson07_NestedTest.java
        │   │   ├── Lesson08_RepeatedAndTimeoutTest.java
        │   │   ├── Lesson10_DynamicTest.java
        │   │   ├── Lesson11_TestInfoAndTempDirTest.java
        │   │   ├── Lesson12_ExtensionTest.java
        │   │   └── TimingExtension.java                         (custom extension used by Lesson12)
        │   └── assignments/                                     ASSIGNMENTS: test classes with code stubs (TODO)
        │       ├── Assignment01_PasswordValidatorTest.java
        │       ├── Assignment02_TemperatureConverterTest.java
        │       ├── Assignment03_ShoppingCartTest.java
        │       ├── Assignment04_FizzBuzzTest.java
        │       ├── Assignment05_RomanNumeralConverterTest.java
        │       └── Assignment06_DynamicTempDirTagsTest.java
        └── resources/learning/_090_junit5_fundamentals/
            └── learn/scores.csv                                 data file for @CsvFileSource in Lesson06
```

**Packages:** `learning._090_junit5_fundamentals.learn` and `learning._090_junit5_fundamentals.assignments` (the same package name in `src/main` and `src/test`). The folder name and package name correspond exactly, and classes are separated from other learning topics by the `_090` prefix.

`learning` is a sibling of `com.sha.taravosh`, so Spring's component scan does not pick these classes up. They are plain JUnit tests and need no Spring context.

**No `pom.xml` change is needed:** `spring-boot-starter-test` (already in a Spring Boot project) brings JUnit Jupiter, AssertJ and Mockito, and the JUnit version is managed by Spring Boot's BOM.

### How to run

IntelliJ: right-click a test class, or the `learn` / `assignments` test folder -> **Run**. Or with Maven from the project root:

```
mvn test                                                              # everything incl. assignment stubs (red)
mvn -Dtest='learning._090_junit5_fundamentals.learn.*' test           # only the demos
mvn -Dtest='learning._090_junit5_fundamentals.assignments.*' test     # only the assignments
mvn -Dtest=Lesson01_FirstTest test                                    # one class
mvn -Dtest='Lesson06*' test                                           # pattern
mvn -Dtest=Lesson07_NestedTest#rejectsNull test                       # one method
mvn -Dtest='learning._090_junit5_fundamentals.learn.*' test -Dgroups=fast
```
Reports: `target/surefire-reports/`.

> The Maven wrapper was not previously configured in this workspace. Use the system `mvn` command shown above, or restore `.mvn/wrapper/maven-wrapper.properties` before using `./mvnw`.

---

## Table of contents
1. What is unit testing, and why
2. JUnit 5 architecture
3. Project setup (Maven, Gradle)
4. Writing a test: anatomy and AAA
5. Annotations cheat sheet
6. Assertions
7. Lifecycle and test instance
8. Display names, ordering, disabling
9. Conditional execution and assumptions
10. Parameterized tests
11. Nested tests
12. Repeated tests, timeouts
13. Tags and filtering
14. Dynamic tests
15. Dependency injection: TestInfo, TestReporter, @TempDir
16. Extension model
17. JUnit 4 vs JUnit 5
18. Good test design (FIRST, naming, what to test)
19. Common mistakes
20. Interview questions
21. `learn/` folder: class guide
22. `assignments/` folder: class guide
23. Quick reference

---

## 1. What is unit testing, and why

A **unit test** checks one small piece of behaviour (a method or class) **in isolation**, automatically, in milliseconds.

Benefits: catches regressions, documents behaviour, makes refactoring safe, gives fast feedback, drives better design.

The test pyramid: many **unit tests** (fast, isolated) -> fewer **integration tests** (several parts + DB/network) -> few **end-to-end tests** (whole system).

---

## 2. JUnit 5 architecture

JUnit 5 = **JUnit Platform** + **JUnit Jupiter** + **JUnit Vintage**.

| Part | Role | Artifacts |
|---|---|---|
| **JUnit Platform** | Foundation to launch test frameworks on the JVM; defines the `TestEngine` API; used by IDEs/build tools | `junit-platform-launcher`, `-engine`, `-console` |
| **JUnit Jupiter** | The new programming model (annotations, assertions) AND the engine that runs it | `junit-jupiter-api` (write tests), `junit-jupiter-engine` (run them), `junit-jupiter-params` (parameterized) |
| **JUnit Vintage** | Engine that runs old JUnit 3/4 tests on the Platform | `junit-vintage-engine` |

- Package for writing tests: `org.junit.jupiter.api`.
- The aggregator artifact `org.junit.jupiter:junit-jupiter` pulls in api + params + engine (used in the poms here).
- Java 8+ is required at runtime (these poms use Java 17).

---

## 3. Project setup

### Maven (standalone project; a Spring Boot project already has this via `spring-boot-starter-test`)
```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.11.4</version>
    <scope>test</scope>
</dependency>

<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.5.2</version>      <!-- 2.22+ needed for JUnit 5 -->
</plugin>
```
Standard Maven layout: production code in `src/main/java`, tests in `src/test/java` (same package as the class under test, which gives access to package-private members), test resources in `src/test/resources`. (This topic mirrors the same folder name in both roots, see above.)

Surefire picks up classes named `Test*`, `*Test`, `*Tests`, `*TestCase`.

### Gradle (Kotlin DSL)
```kotlin
dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.test { useJUnitPlatform() }
```

---

## 4. Writing a test

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    @Test
    void addsTwoNumbers() {
        // Arrange
        Calculator calculator = new Calculator();
        // Act
        int result = calculator.add(2, 3);
        // Assert
        assertEquals(5, result);        // (expected, actual)
    }
}
```

Rules:
- Use `org.junit.jupiter.api.Test`, **not** `org.junit.Test` (JUnit 4) – mixing them is the #1 beginner mistake (test silently not run).
- Test classes and methods **don't need to be public**; they must not be `private` or `static`; return type `void`.
- Test passes when it ends without exception; **fails** on `AssertionFailedError`; is an **error** on any other exception.
- **AAA** = Arrange, Act, Assert. One logical behaviour per test.

---

## 5. Annotations cheat sheet

| Annotation | Purpose |
|---|---|
| `@Test` | Marks a test method |
| `@ParameterizedTest` | Test run once per set of arguments |
| `@RepeatedTest(n)` | Run n times |
| `@TestFactory` | Method that returns dynamic tests |
| `@TestInstance(Lifecycle)` | PER_METHOD (default) or PER_CLASS |
| `@BeforeEach` / `@AfterEach` | Run before / after every test (replaces JUnit 4 `@Before/@After`) |
| `@BeforeAll` / `@AfterAll` | Once per class; must be `static` unless PER_CLASS (replaces `@BeforeClass/@AfterClass`) |
| `@Nested` | Inner (non-static) test class |
| `@DisplayName("...")` | Custom readable name |
| `@DisplayNameGeneration` | Strategy to generate names (e.g. ReplaceUnderscores) |
| `@Disabled("reason")` | Skip test/class (replaces `@Ignore`) |
| `@Tag("x")` | Label for filtering (replaces Categories) |
| `@Timeout(n)` | Fail if test takes too long |
| `@Order(n)` + `@TestMethodOrder` | Explicit order |
| `@ExtendWith` / `@RegisterExtension` | Register extensions (replaces `@RunWith`/`@Rule`) |
| `@TempDir` | Injected temporary directory |
| `@EnabledOnOs`, `@DisabledOnOs`, `@EnabledOnJre`, `@EnabledForJreRange`, `@EnabledIfSystemProperty`, `@EnabledIfEnvironmentVariable`, `@EnabledIf("method")` and their `@Disabled...` twins | Conditional execution |
| `@ValueSource`, `@NullSource`, `@EmptySource`, `@NullAndEmptySource`, `@EnumSource`, `@CsvSource`, `@CsvFileSource`, `@MethodSource`, `@ArgumentsSource` | Argument sources |

---

## 6. Assertions (`org.junit.jupiter.api.Assertions`)

Convention: **expected first, actual second**. Optional last argument: failure message (`String`) or lazy `Supplier<String>`.

| Assertion | Use |
|---|---|
| `assertEquals(exp, act)` / `assertNotEquals` | Value equality (`equals`) |
| `assertEquals(exp, act, delta)` | Doubles/floats with tolerance |
| `assertTrue` / `assertFalse` | Booleans |
| `assertNull` / `assertNotNull` | Nullness |
| `assertSame` / `assertNotSame` | Reference identity (`==`) |
| `assertArrayEquals` | Arrays (deep for nested) |
| `assertIterableEquals` | Iterables element by element, any collection type |
| `assertLinesMatch` | Lines: literal or regex |
| `assertAll("heading", ...)` | **Grouped** – runs all, reports all failures |
| `assertThrows(Type.class, () -> ...)` | Expect exception (accepts subclasses), returns it |
| `assertThrowsExactly` | Exact exception class |
| `assertDoesNotThrow` | No exception (can return the value) |
| `assertInstanceOf(Type.class, obj)` | Type check, returns cast object |
| `assertTimeout(Duration, ...)` | Time limit, same thread, fails after completion |
| `assertTimeoutPreemptively` | Aborts the code in another thread when exceeded |
| `fail("msg")` | Fail explicitly |

Tips:
- Prefer the most specific assertion (`assertEquals(expected, actual)` gives a better failure message than `assertTrue(expected == actual)`).
- To test exceptions, always `assertThrows` – not `try/catch` + `fail()`.
- Third-party fluent libraries (AssertJ, Hamcrest) work with JUnit 5 and give richer assertions; not required here.

---

## 7. Lifecycle and test instance

Per **test class** (default lifecycle = **PER_METHOD**):

```
@BeforeAll (static, once)
   for each @Test:
       new instance of the test class
       @BeforeEach
       @Test
       @AfterEach
@AfterAll (static, once)
```

- A **new instance per test method** guarantees isolation (fields are not shared).
- `@TestInstance(Lifecycle.PER_CLASS)`: one instance for all tests -> `@BeforeAll/@AfterAll` can be non-static; fields are shared (be careful); required for `@BeforeAll` in `@Nested` classes (Java < 16).
- Multiple `@BeforeEach` in one class run in a deterministic but unspecified order. Superclass `@BeforeEach` runs before subclass ones; `@AfterEach` in the reverse order.
- Lifecycle methods can take parameters (`TestInfo`, `TestReporter`, ...).

Use `@BeforeEach` to create fresh objects (the Arrange part shared by all tests); use `@AfterEach` to release resources.

---

## 8. Display names, ordering, disabling

- `@DisplayName("1 + 1 = 2")` – any text, spaces, emoji.
- `@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)` – `factorial_of_five_is_120()` is shown as "factorial of five is 120". Also `Standard`, `Simple`, `IndicativeSentences`.
- `@TestMethodOrder(MethodOrderer.OrderAnnotation.class)` + `@Order(1)`. Other orderers: `MethodName`, `DisplayName`, `Random`. **Tests should not depend on order**; use ordering only for readability or integration scenarios.
- `@Disabled("reason")` on method or class. Always give a reason.

---

## 9. Conditional execution and assumptions

**Declarative conditions** – the test is *skipped* (not failed) if the condition isn't met:

```java
@Test @EnabledOnOs({OS.LINUX, OS.MAC})                    void unixOnly() {}
@Test @DisabledOnOs(OS.WINDOWS)                           void notOnWindows() {}
@Test @EnabledForJreRange(min = JRE.JAVA_17)              void modernJava() {}
@Test @EnabledIfSystemProperty(named = "os.arch", matches = ".*64.*") void x() {}
@Test @EnabledIfEnvironmentVariable(named = "CI", matches = "true")   void ciOnly() {}
@Test @EnabledIf("isWeekday")                             void weekdays() {}   // static boolean isWeekday()
```

**Assumptions** (`org.junit.jupiter.api.Assumptions`) – decided at runtime inside the test:

```java
assumeTrue(System.getenv("DB_URL") != null, "No database configured");  // abort whole test
assumingThat(isCi, () -> assertEquals(10, calc.add(5, 5)));            // only that lambda is conditional
```
Failed assumption -> test **aborted / skipped**, not failed. A failed *assertion* -> failed.

---

## 10. Parameterized tests

Run one test with many inputs. Requires `junit-jupiter-params`.

```java
@ParameterizedTest(name = "{0} + {1} = {2}")
@CsvSource({"1,2,3", "0,0,0", "-5,5,0"})
void addition(int a, int b, int expected) { assertEquals(expected, calc.add(a, b)); }
```

| Source | Description |
|---|---|
| `@ValueSource(ints = {...}, strings = {...}, ...)` | Single argument from literals |
| `@NullSource`, `@EmptySource`, `@NullAndEmptySource` | `null` and/or empty String/collection/array |
| `@EnumSource(Grade.class)` | Enum constants; `names`, `mode = INCLUDE/EXCLUDE/MATCH_ALL/MATCH_ANY` |
| `@CsvSource({"a,1","b,2"})` | Several arguments per row; `delimiter`, `textBlock`, quote with `'`; `''` = empty string; unquoted empty = null |
| `@CsvFileSource(resources = "/data.csv", numLinesToSkip = 1)` | Rows from a classpath file |
| `@MethodSource("name")` | Static factory returning `Stream<Arguments>` (or `Stream<T>`, `Iterable`) |
| `@ArgumentsSource(MyProvider.class)` | Reusable `ArgumentsProvider` |

Details:
- Several sources can be combined on one method (`@NullAndEmptySource` + `@ValueSource`).
- **Implicit conversion**: `"2024-02-29"` -> `LocalDate`, `"A"` -> `Grade.A`, `"5"` -> `int`, etc.
- **Name placeholders**: `{index}`, `{0}`, `{1}`, `{displayName}`, `{arguments}`, `{argumentsWithNames}`.
- `@MethodSource` factory must be `static` unless the class is `@TestInstance(PER_CLASS)`.
- Each invocation is an independent test (full lifecycle: `@BeforeEach` runs for each).

---

## 11. Nested tests

Group tests by scenario/state; reads like a specification.

```java
@DisplayName("A SimpleStack")
class SimpleStackTest {
    SimpleStack<String> stack;
    @BeforeEach void create() { stack = new SimpleStack<>(); }

    @Nested @DisplayName("when new")
    class WhenNew {
        @Test void isEmpty() { assertTrue(stack.isEmpty()); }
    }

    @Nested @DisplayName("after pushing an element")
    class AfterPush {
        @BeforeEach void push() { stack.push("x"); }       // runs AFTER the outer @BeforeEach
        @Test void notEmpty() { assertFalse(stack.isEmpty()); }
    }
}
```
- Inner classes must be **non-static**.
- Outer `@BeforeEach` -> inner `@BeforeEach` -> test -> inner `@AfterEach` -> outer `@AfterEach`.
- Nesting can go several levels deep (`AndAnotherOne` in Lesson07).

---

## 12. Repeated tests and timeouts

```java
@RepeatedTest(value = 5, name = "{displayName} {currentRepetition}/{totalRepetitions}")
void flakyHunter(RepetitionInfo info) { ... }

@Test @Timeout(value = 500, unit = TimeUnit.MILLISECONDS)   // default unit: SECONDS
void fast() { ... }

assertTimeout(Duration.ofSeconds(1), () -> work());              // same thread; fails after completion
assertTimeoutPreemptively(Duration.ofMillis(100), () -> work()); // other thread; aborted on timeout
```
`assertTimeoutPreemptively` runs code in a different thread: `ThreadLocal`s, security context and transactions from the test thread are **not** visible there.

---

## 13. Tags and filtering

```java
@Tag("fast")  @Test void a() {}
@Tag("slow") @Tag("integration") @Test void b() {}
```
```
mvn test -Dgroups=fast
mvn test -DexcludedGroups=slow
mvn test -Dgroups="fast & !flaky"
```
Gradle: `useJUnitPlatform { includeTags("fast"); excludeTags("slow") }`.
Tag names must not contain whitespace, control characters or `, ( ) & | !`.

---

## 14. Dynamic tests

Tests created at run time with `@TestFactory`.

```java
@TestFactory
Stream<DynamicTest> squares() {
    return Stream.of(-3, 0, 4).map(n ->
        dynamicTest("square of " + n, () -> assertTrue(n * n >= 0)));
}
```
- Return type: `Stream`, `Collection`, `Iterable`, `Iterator`, `DynamicNode[]`.
- `DynamicContainer` groups dynamic tests.
- `@BeforeEach/@AfterEach` wrap the **factory**, not each dynamic test.
- Use when the number of cases comes from data (files, DB, generated). For simple tables prefer `@ParameterizedTest`.

---

## 15. Parameter injection

Test and lifecycle methods may declare parameters resolved by extensions:

| Parameter | Provides |
|---|---|
| `TestInfo` | display name, tags, test class, test method |
| `TestReporter` | `publishEntry(key, value)` to the report |
| `RepetitionInfo` | current/total repetition in `@RepeatedTest` |
| `@TempDir Path` / `File` | temporary directory, deleted afterwards |

```java
@Test
void writesFile(@TempDir Path dir) throws IOException {
    Path f = dir.resolve("a.txt");
    Files.writeString(f, "hello");
    assertEquals("hello", Files.readString(f));
}
```
`@TempDir` can also be a field. `static` field = one directory shared by the class.

---

## 16. Extension model

Replaces JUnit 4 `Runner` and `Rule`. An extension implements one or more small interfaces:

| Interface | Hook |
|---|---|
| `BeforeAllCallback` / `AfterAllCallback` | around the class |
| `BeforeEachCallback` / `AfterEachCallback` | around each test incl. lifecycle methods |
| `BeforeTestExecutionCallback` / `AfterTestExecutionCallback` | just around the test body |
| `ParameterResolver` | inject method parameters |
| `ExecutionCondition` | enable/disable tests |
| `TestInstancePostProcessor` | post-process the test instance (e.g. dependency injection) |
| `TestExecutionExceptionHandler` | handle exceptions |
| `TestWatcher` | observe results |

Registering:
```java
@ExtendWith(TimingExtension.class)            // declarative (class or method)
class MyTest { }

@RegisterExtension static MyExtension ext = new MyExtension("config");  // programmatic
```
or automatic via `ServiceLoader` (`junit.jupiter.extensions.autodetection.enabled=true`).

Typical real-world ones: `MockitoExtension` (mocks), `SpringExtension` (Spring context). See `TimingExtension.java`.

---

## 17. JUnit 4 vs JUnit 5

| | JUnit 4 | JUnit 5 |
|---|---|---|
| Package | `org.junit` | `org.junit.jupiter.api` |
| Test | `@Test` (public) | `@Test` (any visibility except private) |
| Before/After each | `@Before` / `@After` | `@BeforeEach` / `@AfterEach` |
| Before/After class | `@BeforeClass` / `@AfterClass` | `@BeforeAll` / `@AfterAll` |
| Ignore | `@Ignore` | `@Disabled` |
| Categories | `@Category` | `@Tag` |
| Extensions | `@RunWith`, `@Rule`, `@ClassRule` (one runner only) | `@ExtendWith`, `@RegisterExtension` (many) |
| Expected exception | `@Test(expected=...)` | `assertThrows` |
| Timeout | `@Test(timeout=...)` | `@Timeout` |
| Message position | first argument | **last** argument |
| Assumptions | `Assume` | `Assumptions` (+ `assumingThat`) |
| Nested / dynamic / parameterized in core | no (separate runners) | yes |
| Lambdas | no | yes (`assertAll`, `assertThrows`, suppliers) |
| Java version | 5+ | 8+ |

Mixed projects: add `junit-vintage-engine` to run old tests on the JUnit Platform.

---

## 18. Good test design

**F.I.R.S.T.** – Fast, Isolated/Independent, Repeatable, Self-validating, Timely.

- **Name** tests by behaviour: `withdrawMoreThanBalance_throwsInsufficientFunds`, or use `@DisplayName`.
- **One reason to fail** per test (but several asserts on one result are fine; use `assertAll`).
- **Test boundaries**: 0, 1, many, negative, max, null, empty, off-by-one (length 7 vs 8).
- **Test failure paths**, not only the happy path.
- **No logic in tests** (no loops/ifs that mirror the implementation).
- **No dependencies between tests**; no shared mutable state.
- **Don't test the framework or getters/setters** without logic; do test behaviour and edge cases.
- **Isolate collaborators** (DB, network, clock) with fakes or mocks (Mockito – next topic).
- Keep tests as readable as production code; failures should explain themselves (messages, `@DisplayName`).
- **TDD**: Red (write a failing test) -> Green (simplest code to pass) -> Refactor.

---

## 19. Common mistakes

1. Importing JUnit 4's `org.junit.Test` -> test not discovered by Jupiter.
2. Missing surefire 2.22+/3.x or `useJUnitPlatform()` -> "No tests found".
3. Swapping `expected` and `actual` -> misleading failure message.
4. `assertEquals(0.3, 0.1 + 0.2)` without delta (floating point).
5. `assertEquals` on arrays (reference compare) -> use `assertArrayEquals`.
6. `try { ...; fail(); } catch (...) {}` instead of `assertThrows`.
7. Relying on test order or shared state (works alone, fails in the suite).
8. Making test methods/classes `private` or `static`.
9. Non-static `@BeforeAll`/`@MethodSource` without `PER_CLASS` -> `JUnitException`.
10. Expecting `@BeforeEach` to run before every *dynamic* test.
11. Writing a `@ParameterizedTest` without an argument source (error) or with the wrong number/type of parameters.
12. Using `assertTimeout` expecting the code to be interrupted (use `assertTimeoutPreemptively`/`@Timeout`).
13. Nested class declared `static` -> not run as `@Nested`.
14. Catching `AssertionError` or swallowing exceptions inside a test.
15. Testing private methods directly - test through public behaviour instead.

---

## 20. Interview questions

1. What are the three sub-projects of JUnit 5? *(Platform, Jupiter, Vintage)*
2. Differences between JUnit 4 and 5? *(Section 17)*
3. What does `@BeforeEach` vs `@BeforeAll` do? Why must `@BeforeAll` be static?
4. How do you test that a method throws an exception? What does `assertThrows` return?
5. `assertAll` vs several assertion lines?
6. How does JUnit 5 isolate tests? *(new instance per method)* How do you change it? *(`@TestInstance(PER_CLASS)`)*
7. What is a parameterized test? Name the argument sources.
8. How do you skip a test? *(`@Disabled`, conditions, assumptions)* Difference between a failed assumption and a failed assertion?
9. What are `@Nested` tests good for?
10. What is `@TestFactory`? How do dynamic tests differ from parameterized tests?
11. How do you group/filter tests? *(`@Tag`, `-Dgroups`)*
12. What is the extension model? Name some extension points.
13. `assertTimeout` vs `assertTimeoutPreemptively` vs `@Timeout`?
14. How do you delete temp files created in a test automatically? *(`@TempDir`)*
15. What is `TestInfo`? `TestReporter`?
16. What is TDD? Describe red-green-refactor.
17. How do you run JUnit 4 tests on JUnit 5? *(Vintage engine)*
18. How do you control the order of tests? Should you?
19. What makes a good unit test? *(FIRST)*
20. What does `assertEquals(a, b)` use to compare? *(`equals`)* And `assertSame`? *(`==`)*

---

## 21. `learn/` folder: class guide

Classes under test (`src/main/java/learning/_090_junit5_fundamentals/learn/`):

| Class | Purpose |
|---|---|
| `Calculator` | add/subtract/multiply/divide(ArithmeticException)/average/isEven/isPrime/factorial(IllegalArgumentException) |
| `StringUtils` | null-safe `reverse`, `isPalindrome`, `capitalize`, `isBlank`, `countWords` |
| `BankAccount` + `InsufficientFundsException` | stateful object: deposit/withdraw, validation -> shows lifecycle |
| `Grade` | enum with `fromScore` -> enum and CSV conversion in parameterized tests |
| `SimpleStack<T>` | state-dependent behaviour (empty / non-empty) -> nested tests |
| `SlowTask` | sleeps -> timeout demos |

Demo classes (`src/test/java/learning/_090_junit5_fundamentals/learn/`) – suggested order 01 -> 12:

| Class | Topic | Key takeaway |
|---|---|---|
| `Lesson01_FirstTest` | `@Test`, `assertEquals/True/False`, AAA | Simplest possible test |
| `Lesson02_AssertionsTest` | every assertion type | `assertAll`, `assertThrows` (returns exception), delta for doubles |
| `Lesson03_LifecycleTest` | `@BeforeAll/@BeforeEach/@AfterEach/@AfterAll` | New instance per test; read the console order |
| `Lesson03b_PerClassLifecycleTest` | `@TestInstance(PER_CLASS)` | Shared instance, non-static `@BeforeAll` |
| `Lesson04_DisplayNameAndOrderTest` | `@DisplayName`, `ReplaceUnderscores`, `@Order`, `@Disabled` | Readable reports |
| `Lesson05_ConditionsAndAssumptionsTest` | OS/JRE/property/env/`@EnabledIf`, `assumeTrue`, `assumingThat` | Skip vs fail |
| `Lesson06_ParameterizedTest` | all argument sources + custom provider + conversion | One test, many inputs |
| `Lesson07_NestedTest` | `@Nested` stack scenarios | Outer-to-inner `@BeforeEach` |
| `Lesson08_RepeatedAndTimeoutTest` | `@RepeatedTest`, `RepetitionInfo`, `@Timeout`, `assertTimeout*` | Time limits |
| `Lesson10_DynamicTest` | `@TestFactory`, `DynamicTest`, `DynamicContainer` | Tests from runtime data |
| `Lesson11_TestInfoAndTempDirTest` | `TestInfo`, `TestReporter`, `@TempDir` | Parameter injection |
| `Lesson12_ExtensionTest` + `TimingExtension` | custom extension with `@ExtendWith` | Extension callbacks |

Tags (`Lesson09`) are demonstrated by the nested `Lesson09_TagsTest` class inside `Lesson03b_PerClassLifecycleTest.java`.

`src/test/resources/learning/_090_junit5_fundamentals/learn/scores.csv` feeds `@CsvFileSource` in Lesson06 (classpath path `/learning/_090_junit5_fundamentals/learn/scores.csv`).

---

## 22. `assignments/` folder: class guide

Each assignment is a test class in `src/test/java/learning/_090_junit5_fundamentals/assignments/` with `fail("TODO")` placeholders. The class it exercises is in `src/main/java/learning/_090_junit5_fundamentals/assignments/` (for Assignment 5 you edit that main class: `RomanNumeralConverter`). All stubs fail (red) until you finish them.

| Assignment | Class under test | Skills practised | Your job |
|---|---|---|---|
| `Assignment01_PasswordValidatorTest` | `PasswordValidator` | `assertTrue/False`, `assertAll`, `@DisplayName`, boundary values, failure messages | Write tests for valid/null/short/missing character class cases |
| `Assignment02_TemperatureConverterTest` | `TemperatureConverter` | `@BeforeEach`, doubles with delta, `assertThrows` message check, `assertDoesNotThrow` | Freezing/boiling/-40 points, below absolute zero, exact absolute zero |
| `Assignment03_ShoppingCartTest` | `ShoppingCart` | `@Nested` by state, outer+inner `@BeforeEach`, `assertAll`, discount boundaries | New cart / cart with items / invalid input scenarios |
| `Assignment04_FizzBuzzTest` | `FizzBuzz` | `@ValueSource`, `@CsvSource`, `@MethodSource`, (bonus) `@CsvFileSource` | Parameterize Fizz, Buzz, FizzBuzz, plain numbers, invalid inputs |
| `Assignment05_RomanNumeralConverterTest` | **`RomanNumeralConverter` (you implement it)** | TDD: red -> green -> refactor | Tests are complete and must not change. Implement `toRoman` / `fromRoman` until all pass |
| `Assignment06_DynamicTempDirTagsTest` | `DateUtils`, `WordCounter` | `@TestFactory`, `@TempDir`, `@Tag`, `@Timeout`, `assumeTrue` | Dynamic leap-year tests, word counting in temp files, fast tagged test |

Working method:
1. Run `mvn -Dtest='learning._090_junit5_fundamentals.assignments.*' test` (or the `assignments` test folder in IntelliJ) - see the red stubs.
2. Do one assignment at a time: `mvn -Dtest=Assignment01_PasswordValidatorTest test`.
3. Make each test fail for the right reason first (temporarily break the implementation or the expectation), then make it pass.
4. For Assignment 5, commit after each green step. Hints: use a table of value/symbol pairs (1000 M, 900 CM, ..., 1 I) for `toRoman`; for `fromRoman` parse then convert back and compare with the input to reject malformed numerals like `IIII`, `VX`.
5. Bonus: measure what your tests cover (JaCoCo) and mutate the production code to check your tests notice.

---

## 23. Quick reference

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

@DisplayName("Account")
class AccountTest {
    BankAccount account;

    @BeforeEach void setUp()  { account = new BankAccount("Asha", 100); }
    @AfterEach  void tearDown() { /* release resources */ }

    @Test @DisplayName("deposit increases balance")
    void deposit() {
        account.deposit(50);
        assertEquals(150.0, account.getBalance(), 0.001);
    }

    @Test
    void overdraft() {
        var ex = assertThrows(InsufficientFundsException.class, () -> account.withdraw(500));
        assertTrue(ex.getMessage().contains("500"));
    }

    @ParameterizedTest @ValueSource(ints = {0, -5})
    void invalidDeposit(int amount) {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(amount));
    }

    @Nested class WhenEmpty { /* ... */ }

    @Test @Disabled("until feature X") void later() {}
    @Test @Tag("slow") @Timeout(2) void slowOne() {}
}
```

Commands: `mvn test` · `mvn -Dtest=ClassName#method test` · `mvn test -Dgroups=fast` · `mvn -q test`.

Spring Boot note: `spring-boot-starter-test` bundles JUnit Jupiter, AssertJ, Mockito and Spring's test support (`@SpringBootTest`, `@WebMvcTest`, ...), so everything in these notes carries over. Next topics: **Mockito** (mocking collaborators), **AssertJ** (fluent assertions), **JaCoCo** (coverage), Spring Boot Test.
