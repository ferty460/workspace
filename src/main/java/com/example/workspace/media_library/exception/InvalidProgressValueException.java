package com.example.workspace.media_library.exception;

import com.example.workspace.core.exception.ApiException;
import org.springframework.http.HttpStatus;

public class InvalidProgressValueException extends ApiException {

    public InvalidProgressValueException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }

}