package learning._020_static_keyword_in_depth.learn;

public class Demo01_ClassVsInstance {
    static int classCount;
    int instanceCount;

    void incrementInstance() { instanceCount++; }
    static void incrementClass() { classCount++; }

    public static void main(String[] args) {
        Demo01_ClassVsInstance a = new Demo01_ClassVsInstance();
        Demo01_ClassVsInstance b = new Demo01_ClassVsInstance();

        a.incrementInstance();
        b.incrementInstance();
        incrementClass();

        System.out.println("a instance=" + a.instanceCount + ", b instance=" + b.instanceCount);
        System.out.println("shared classCount=" + classCount);
        System.out.println("static access through instance=" + a.classCount + " (avoid: misleading)");
    }
}

