package learning._090_junit5_fundamentals.learn;

/** Simulates slow work for timeout demos. */
public class SlowTask {
    public String run(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted", e);
        }
        return "done after " + millis + "ms";
    }
}
