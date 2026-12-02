package vn.funix.fx22724.java.asm04.common;

public class CustomerIdNotValidException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public CustomerIdNotValidException(String message) {
        super(message);
    }
}
