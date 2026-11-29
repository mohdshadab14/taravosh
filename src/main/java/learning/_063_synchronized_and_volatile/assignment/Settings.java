package learning._063_synchronized_and_volatile.assignment;

/** Immutable value object used by ConfigHolder (records are immutable). */
public record Settings(String host, int port) { }
