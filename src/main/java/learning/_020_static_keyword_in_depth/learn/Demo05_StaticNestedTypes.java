package learning._020_static_keyword_in_depth.learn;

public class Demo05_StaticNestedTypes {
    private static final String PREFIX = "User-";

    public static class Builder {
        private String name;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Demo05_StaticNestedTypes build() {
            return new Demo05_StaticNestedTypes(PREFIX + name);
        }
    }

    private final String value;

    private Demo05_StaticNestedTypes(String value) {
        this.value = value;
    }

    public static void main(String[] args) {
        Demo05_StaticNestedTypes user = new Builder().name("Asha").build();
        System.out.println("built=" + user.value);
    }
}

