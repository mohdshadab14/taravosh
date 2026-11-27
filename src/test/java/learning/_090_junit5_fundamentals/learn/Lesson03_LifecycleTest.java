package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

/**
 * LESSON 3 - Lifecycle callbacks (default: PER_METHOD instance lifecycle).
 *
 * Order for each class:
 *   @BeforeAll (static, once)
 *     new instance -> @BeforeEach -> @Test -> @AfterEach     (repeated for EVERY test method)
 *   @AfterAll  (static, once)
 *
 * Run it and read the console output to see the order.
 * Because JUnit creates a NEW test class instance per test, fields are never shared between tests.
 */
class Lesson03_LifecycleTest {

    private static int instancesCreated = 0;
    private BankAccount account;

    Lesson03_LifecycleTest() {
        instancesCreated++;
        System.out.println("  constructor (instance #" + instancesCreated + ")");
    }

    @BeforeAll
    static void beforeAll() {
        System.out.println("@BeforeAll   - once before all tests (e.g. start a server)");
    }

    @BeforeEach
    void beforeEach() {
        account = new BankAccount("Asha", 100.0);
        System.out.println("  @BeforeEach - fresh account created");
    }

    @AfterEach
    void afterEach() {
        System.out.println("  @AfterEach  - cleanup after each test");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("@AfterAll    - once after all tests; instances created = " + instancesCreated);
    }

    @Test
    void depositIncreasesBalance() {
        account.deposit(50);
        assertEquals(150.0, account.getBalance(), 0.001);
    }

    @Test
    void withdrawDecreasesBalance() {
        account.withdraw(30);
        assertEquals(70.0, account.getBalance(), 0.001);
    }

    @Test
    void eachTestStartsWithFreshState() {
        // Other tests changed THEIR accounts, not this one
        assertEquals(100.0, account.getBalance(), 0.001);
        assertEquals(0, account.getTransactionCount());
    }

    @Test
    void overdraftThrowsCustomException() {
        InsufficientFundsException ex =
                assertThrows(InsufficientFundsException.class, () -> account.withdraw(500));
        assertTrue(ex.getMessage().contains("500"));
        assertEquals(100.0, account.getBalance(), 0.001);   // unchanged after failure
    }
}
