package cz.kuzna.farm.demo.entrypoint.rest.error;

import cz.kuzna.farm.demo.core.error.domain.ErrorCode;
import cz.kuzna.farm.demo.core.error.exception.NotFoundException;
import cz.kuzna.farm.demo.core.error.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class GeneralExceptionErrorHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<cz.kuzna.farm.demo.rest.animal.model.Error> handleRuntimeException(RuntimeException e) {

        log.error(e.getMessage());
        // sentryLogger.logException(e, SentryLevel.ERROR)

        var generalError = new cz.kuzna.farm.demo.rest.animal.model.Error()
            .message(e.getMessage())
            .code(ErrorCode.GENERAL_ERROR.name());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(generalError);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<cz.kuzna.farm.demo.rest.animal.model.Error> handleRuntimeException(ValidationException e) {

        log.error(e.getMessage());

        var generalError = new cz.kuzna.farm.demo.rest.animal.model.Error()
            .message(e.getMessage())
            .code(e.getErrorCode().name());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(generalError);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<cz.kuzna.farm.demo.rest.animal.model.Error> handleRuntimeException(NotFoundException e) {

        log.error(e.getMessage());

        var generalError = new cz.kuzna.farm.demo.rest.animal.model.Error()
            .message(e.getMessage())
            .code(ErrorCode.NOT_FOUND.name());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(generalError);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<cz.kuzna.farm.demo.rest.animal.model.Error> handleRuntimeException(MethodArgumentNotValidException e) {

        log.error(e.getMessage());

        var errors = new StringBuilder();

        e.getBindingResult()
            .getFieldErrors()
            .forEach(
                fieldError -> errors.append(fieldError.getField())
                    .append(": ")
                    .append(fieldError.getDefaultMessage())
                    .append("\n"));

        var generalError = new cz.kuzna.farm.demo.rest.animal.model.Error()
            .message(errors.toString())
            .code(ErrorCode.FIELD_INVALID.name());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(generalError);
    }

}
