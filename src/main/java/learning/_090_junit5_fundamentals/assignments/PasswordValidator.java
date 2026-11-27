package learning._090_junit5_fundamentals.assignments;

/** Rules: not null, length >= 8, at least one upper-case letter, one lower-case letter and one digit. */
public class PasswordValidator {

    public boolean isValid(String password) {
        if (password == null || password.length() < 8) return false;
        boolean upper = false, lower = false, digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
        }
        return upper && lower && digit;
    }
}
