package _063_synchronized_and_volatile.assignments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import learning._063_synchronized_and_volatile.assignment.Account;
import learning._063_synchronized_and_volatile.assignment.Bank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for Assignment 2: Account and Bank.transfer. */
class Assignment02_BankTest {

    private final Bank bank = new Bank();

    @Test
    @DisplayName("Account: deposit / tryWithdraw / validation")
    void accountBasics() {
        Account a = new Account(1, 100);
        a.deposit(50);
        assertEquals(150, a.getBalance());
        assertTrue(a.tryWithdraw(100));
        assertEquals(50, a.getBalance());
        assertFalse(a.tryWithdraw(51));
        assertEquals(50, a.getBalance());
        assertThrows(IllegalArgumentException.class, () -> a.deposit(0));
        assertThrows(IllegalArgumentException.class, () -> a.tryWithdraw(-5));
    }

    @Test
    @DisplayName("Account: concurrent deposits are not lost")
    void accountConcurrentDeposits() {
        Account a = new Account(1, 0);
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(8, () -> {
                    for (int i = 0; i < 20_000; i++) a.deposit(1);
                }));
        assertEquals(160_000, a.getBalance());
    }

    @Test
    @DisplayName("transfer: moves money, rejects insufficient funds and bad arguments")
    void transferRules() {
        Account a = new Account(1, 100);
        Account b = new Account(2, 0);
        assertTrue(bank.transfer(a, b, 60));
        assertEquals(40, a.getBalance());
        assertEquals(60, b.getBalance());
        assertFalse(bank.transfer(a, b, 41));
        assertEquals(40, a.getBalance());
        assertEquals(60, b.getBalance());
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(a, a, 1));
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(a, b, 0));
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(a, b, -1));
    }

    @Test
    @DisplayName("transfer: opposite directions at the same time neither deadlock nor lose money")
    void oppositeTransfersConserveMoney() {
        Account a = new Account(1, 1_000_000);
        Account b = new Account(2, 1_000_000);
        AtomicInteger thread = new AtomicInteger();
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(8, () -> {
                    boolean forward = thread.getAndIncrement() % 2 == 0;
                    for (int i = 0; i < 20_000; i++) {
                        if (forward) bank.transfer(a, b, 1); else bank.transfer(b, a, 1);
                    }
                }));
        assertEquals(2_000_000, a.getBalance() + b.getBalance(), "money must be conserved");
    }

    @Test
    @DisplayName("transfer: locks are acquired in id order (does not hold the HIGHER id lock while waiting for the lower one)")
    void locksAreAcquiredInIdOrder() throws Exception {
        Account low = new Account(1, 1_000);
        Account high = new Account(2, 1_000);
        AtomicBoolean probeGotHigh = new AtomicBoolean();
        AtomicBoolean transferDone = new AtomicBoolean();
        Thread transferThread;
        synchronized (low) {                                          // we block the LOWER id account
            transferThread = ConcurrencyTestSupport.startThread(() -> {
                bank.transfer(high, low, 10);                         // direction: high -> low
                transferDone.set(true);
            });
            Thread.sleep(300);                                        // transfer thread is now waiting for 'low'
            Thread probe = ConcurrencyTestSupport.startThread(() -> {
                synchronized (high) { probeGotHigh.set(true); }       // can anyone still lock 'high'?
            });
            probe.join(1_000);
            assertTrue(probeGotHigh.get(),
                    "transfer must lock the lower id FIRST; it is holding the higher id lock while waiting (deadlock risk)");
            assertFalse(transferDone.get(), "transfer cannot complete while 'low' is locked from outside");
        }
        transferThread.join(2_000);
        assertTrue(transferDone.get());
        assertEquals(1_010, low.getBalance());
        assertEquals(990, high.getBalance());
    }
}
