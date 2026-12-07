package com.example.workspace.media_library.exception;

import com.example.workspace.core.exception.ApiException;
import com.example.workspace.media_library.model.media.MediaType;
import org.springframework.http.HttpStatus;

public class MediaTypeChangeException extends ApiException {

    public MediaTypeChangeException(MediaType wrongType) {
        super("Cannot change media type. Wrong type: " + wrongType, HttpStatus.CONFLICT);
    }

}
