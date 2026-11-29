package learning._020_static_keyword_in_depth.learn;

class StaticParentMethod {
    static void printType() { System.out.println("Parent type"); }
}

class StaticChildMethod extends StaticParentMethod {
    static void printType() { System.out.println("Child type"); }
}

public class Demo06_CommonMistakes {
    int instanceValue = 7;

    void instanceMethod() { System.out.println(instanceValue); }

    static void legalStaticMethod() { System.out.println("no object required"); }

    public static void main(String[] args) {
        StaticParentMethod reference = new StaticChildMethod();
        reference.printType(); // static dispatch uses the declared type

        Demo06_CommonMistakes object = new Demo06_CommonMistakes();
        object.instanceMethod();
        object.legalStaticMethod(); // compiles, but is misleading
        legalStaticMethod();

        System.out.println("This static call does not dynamically dispatch: " + reference.getClass().getSimpleName());
    }
}

