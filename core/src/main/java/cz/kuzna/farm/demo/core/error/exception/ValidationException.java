package cz.kuzna.farm.demo.core.error.exception;

import cz.kuzna.farm.demo.core.error.domain.ErrorCode;
import lombok.Getter;

@Getter
public class ValidationException extends RuntimeException {

    private final ErrorCode errorCode;

    public ValidationException(String message, ErrorCode errorCode) {

        super(message);
        this.errorCode = errorCode;
    }
}
