package com.example.workspace.media_library.exception;

import com.example.workspace.core.exception.ApiException;
import com.example.workspace.media_library.model.media.MediaType;
import org.springframework.http.HttpStatus;

public class InvalidProgressTypeException extends ApiException {

    public InvalidProgressTypeException(MediaType mediaType) {
        super("Progress tracking not supported for media type: " + mediaType, HttpStatus.BAD_REQUEST);
    }

}
