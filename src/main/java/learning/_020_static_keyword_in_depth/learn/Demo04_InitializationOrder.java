package learning._020_static_keyword_in_depth.learn;

class StaticParent {
    static { System.out.println("1. Parent static block"); }
    { System.out.println("3. Parent instance block"); }
    StaticParent() { System.out.println("4. Parent constructor"); }
}

public class Demo04_InitializationOrder extends StaticParent {
    static String first = say("2a. Static field first");

    static {
        System.out.println("2b. Child static block");
    }

    String instanceField = say("5a. Child instance field");

    { System.out.println("5b. Child instance block"); }

    Demo04_InitializationOrder() { System.out.println("6. Child constructor"); }

    static String say(String message) {
        System.out.println(message);
        return message;
    }

    public static void main(String[] args) {
        System.out.println("--- creating object ---");
        new Demo04_InitializationOrder();
    }
}

