package checkers.model;

public class MoveResult {
    private final boolean valid;
    private final String message;

    private MoveResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    public static MoveResult ok(String msg) {
        return new MoveResult(true, msg);
    }

    public static MoveResult error(String msg) {
        return new MoveResult(false, msg);
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }
}