package com.example.workspace.finance.exception;

import com.example.workspace.core.exception.ApiException;
import com.example.workspace.finance.model.OperationType;
import org.springframework.http.HttpStatus;

public class CategoryTypeMismatchException extends ApiException {

    public CategoryTypeMismatchException(OperationType type) {
        super("Category type mismatch: expected " + type, HttpStatus.BAD_REQUEST);
    }

}
