package learning._090_junit5_fundamentals.learn;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store;

/**
 * A custom JUnit 5 extension: prints how long each test took.
 * Extension points are separate small interfaces; implement only those you need.
 */
public class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

    private static final Namespace NAMESPACE = Namespace.create(TimingExtension.class);
    private static final String START = "start";

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        getStore(context).put(START, System.nanoTime());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long start = getStore(context).remove(START, long.class);
        long micros = (System.nanoTime() - start) / 1_000;
        System.out.printf("[Timing] %s took %d microseconds%n", context.getRequiredTestMethod().getName(), micros);
    }

    private Store getStore(ExtensionContext context) {
        return context.getStore(NAMESPACE);
    }
}
