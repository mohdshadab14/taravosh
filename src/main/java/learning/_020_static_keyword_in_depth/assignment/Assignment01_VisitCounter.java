package learning._020_static_keyword_in_depth.assignment;

/**
 * ASSIGNMENT 1 - Static Fields
 * Track visits across every instance. Implement recordVisit(), getVisitCount(), and reset().
 * Expected: after a.recordVisit(), b.recordVisit(), count is 2; reset makes 0.
 */
public class Assignment01_VisitCounter {
    private static int visitCount;

    public static void recordVisit() { throw new UnsupportedOperationException("TODO"); }
    public static int getVisitCount() { throw new UnsupportedOperationException("TODO"); }
    public static void reset() { throw new UnsupportedOperationException("TODO"); }

    public static void main(String[] args) {
        recordVisit();
        recordVisit();
        System.out.println("visits=" + getVisitCount());
        reset();
        System.out.println("visits after reset=" + getVisitCount());
    }
}

