package com.example.properly.locking.websafe;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** A lost race is the client's business, not a server error: 409 with an explanation. */
@RestControllerAdvice
public class ConflictAdvice {

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail conflict(ObjectOptimisticLockingFailureException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The product was changed by someone else at the same time. Reload it and try again.");
        problem.setTitle("Conflict");
        return problem;
    }
}
