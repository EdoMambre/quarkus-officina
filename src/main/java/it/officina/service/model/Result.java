package it.officina.service.model;

import lombok.Getter;

@Getter
public class Result {

    private final boolean ok;
    private final String errorMessage;

    private Result(boolean ok, String errorMessage) {
        this.ok = ok;
        this.errorMessage = errorMessage;
    }

    public static Result success() {
        return new Result(true, null);
    }

    public static Result error(String message) {
        return new Result(false, message);
    }
}