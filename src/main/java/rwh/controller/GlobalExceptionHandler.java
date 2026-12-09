package rwh.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import rwh.exception.InvalidInputException;
import rwh.exception.InsufficientWaterException;
import rwh.exception.DataAccessException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidInput(
            InvalidInputException e) {

        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(InsufficientWaterException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleInsufficientWater(
            InsufficientWaterException e) {

        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleDatabaseError(
            DataAccessException e) {

        e.printStackTrace();

        return Map.of(
                "error", "A database operation failed"
        );
    }
}