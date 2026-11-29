package learning._020_static_keyword_in_depth.learn;

import java.util.concurrent.atomic.AtomicInteger;

public class Demo03_StaticFields {
    public static final String APPLICATION = "Taravosh";
    static int plainCounter;
    static final AtomicInteger safeCounter = new AtomicInteger();

    public static void main(String[] args) {
        Demo03_StaticFields one = new Demo03_StaticFields();
        Demo03_StaticFields two = new Demo03_StaticFields();

        one.plainCounter++;
        two.plainCounter++;
        safeCounter.incrementAndGet();

        System.out.println(APPLICATION);
        System.out.println("plainCounter (shared)=" + plainCounter);
        System.out.println("safeCounter=" + safeCounter.get());
    }
}

