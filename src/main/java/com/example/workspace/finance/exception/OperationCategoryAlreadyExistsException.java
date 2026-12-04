package com.example.workspace.finance.exception;

import com.example.workspace.core.exception.ApiException;
import com.example.workspace.finance.model.OperationType;
import org.springframework.http.HttpStatus;

public class OperationCategoryAlreadyExistsException extends ApiException {

    public OperationCategoryAlreadyExistsException(String name, OperationType type) {
        super("Operation category already exists: " + name + ", " + type.toString(), HttpStatus.CONFLICT);
    }

}
