package com.easytobuy.customer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleCustomerNotFound(CustomerNotFoundException ex){
      return ProblemDetail.forStatusAndDetail(
               HttpStatus.NOT_FOUND,
               ex.getMessage()
       );

    }

    @ExceptionHandler(CustomerAlreadyExistException.class)
    public ProblemDetail handleCustomerAlreadyExist(CustomerAlreadyExistException ex){
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }
}
