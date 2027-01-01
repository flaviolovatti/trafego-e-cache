package trafego.common;

import java.util.Objects;

/**
 * Autoverificações usadas dentro das demos. Os cadernos não dependem de biblioteca de teste: uma demo que
 * confere o que afirma falha com código de saída diferente de zero, e o {@code scripts/run_all.sh} pega a falha.
 */
public final class Checks {

    private Checks() {
    }

    public static void that(boolean condition, String message) {
        if (!condition) throw new AssertionError("CHECK FAILED: " + message);
    }

    public static void equal(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("CHECK FAILED: " + message + " (expected <" + expected + "> but was <" + actual + ">)");
        }
    }
}
