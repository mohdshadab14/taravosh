package learning._020_static_keyword_in_depth.assignment;

/**
 * ASSIGNMENT 6 - Predict and Explain
 * Run this class and explain every line. Static methods are hidden by signature, not dispatched.
 */
class HidingParent {
    static String describe() { return "parent"; }
}

class HidingChild extends HidingParent {
    static String describe() { return "child"; }
}

public class Assignment06_PredictAndExplain {
    private static String first = record("1-static-field");

    static { record("2-static-block"); }

    private String instance = record("3-instance-field");

    { record("4-instance-block"); }

    public Assignment06_PredictAndExplain() { record("5-constructor"); }

    private static String record(String value) {
        System.out.println(value);
        return value;
    }

    public static void main(String[] args) {
        HidingParent parentReference = new HidingChild();
        System.out.println("declared static call=" + parentReference.describe());
        System.out.println("actual runtime class=" + parentReference.getClass().getSimpleName());
        new Assignment06_PredictAndExplain();
    }
}

