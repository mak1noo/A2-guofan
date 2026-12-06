/** Validates values shared by the domain model and its line-based backup. */
final class Check {
    private Check() { }

    /** Accepts printable single-field text in the project's tab-delimited format. */
    static String text(String value, String field) {
        if (value == null || value.trim().isEmpty() || value.indexOf('\t') >= 0
                || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new IllegalArgumentException(field + " requires nonblank, single-field text");
        }
        return value;
    }

    /** Keeps leading zeroes and admits only ASCII decimal digits. */
    static String id(String value) {
        text(value, "ID");
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                throw new IllegalArgumentException("ID must contain digits only: " + value);
            }
        }
        return value;
    }

    /** Validates counters before construction or restoration. */
    static int minimum(int value, int minimum, String field) {
        if (value < minimum) {
            throw new IllegalArgumentException(field + " must be at least " + minimum);
        }
        return value;
    }
}
