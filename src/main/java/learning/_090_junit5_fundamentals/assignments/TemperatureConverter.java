package learning._090_junit5_fundamentals.assignments;

public class TemperatureConverter {

    public static final double ABSOLUTE_ZERO_C = -273.15;

    public double celsiusToFahrenheit(double celsius) {
        requireAboveAbsoluteZero(celsius);
        return celsius * 9.0 / 5.0 + 32;
    }

    public double fahrenheitToCelsius(double fahrenheit) {
        double celsius = (fahrenheit - 32) * 5.0 / 9.0;
        requireAboveAbsoluteZero(celsius);
        return celsius;
    }

    public double celsiusToKelvin(double celsius) {
        requireAboveAbsoluteZero(celsius);
        return celsius + 273.15;
    }

    private void requireAboveAbsoluteZero(double celsius) {
        if (celsius < ABSOLUTE_ZERO_C) {
            throw new IllegalArgumentException("Below absolute zero: " + celsius);
        }
    }
}
