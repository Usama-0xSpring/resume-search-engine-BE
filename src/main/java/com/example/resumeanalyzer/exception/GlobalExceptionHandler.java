package com.example.resumeanalyzer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception)
    {
        log.warn("Resource not found: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(UnsupportedResumeFormatException.class)
    public ProblemDetail handleUnsupportedFormat(UnsupportedResumeFormatException exception)
    {
        log.warn("Unsupported resume format: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(ResumeProcessingException.class)
    public ProblemDetail handleProcessingError(ResumeProcessingException exception)
    {
        log.error("Resume processing error: {}", exception.getMessage(), exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception)
    {
        log.warn("Validation error: {}", exception.getBody()
                                                  .getDetail());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getBody()
                                                                                 .getDetail());
    }
}
