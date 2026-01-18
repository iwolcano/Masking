package com.nbpromax.masking.exception;

public class MaskingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MaskingException(String message) {
        super(message);
    }

    public MaskingException(String message, Throwable cause) {
        super(message, cause);
    }

    public MaskingException(Throwable cause) {
        super(cause);
    }

    public static MaskingException of(String message) {
        return new MaskingException(message);
    }

    public static MaskingException of(String message, Throwable cause) {
        if (cause instanceof MaskingException) {
            return (MaskingException) cause;
        }
        return new MaskingException(message, cause);
    }

    public static MaskingException of(Throwable cause) {
        if (cause instanceof MaskingException) {
            return (MaskingException) cause;
        }
        return new MaskingException(cause);
    }
}
