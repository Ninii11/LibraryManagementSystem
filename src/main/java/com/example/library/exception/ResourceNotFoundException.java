package com.example.library.exception;

/** Carries a message key (see messages.properties) and its arguments. */
public class ResourceNotFoundException extends RuntimeException {

    private final String code;
    private final transient Object[] args;

    public ResourceNotFoundException(String code, Object... args) {
        super(code);
        this.code = code;
        this.args = args;
    }

    public String getCode() {
        return code;
    }

    public Object[] getArgs() {
        return args;
    }
}
