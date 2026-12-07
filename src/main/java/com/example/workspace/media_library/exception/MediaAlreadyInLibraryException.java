package com.example.workspace.media_library.exception;

import com.example.workspace.core.exception.ApiException;
import org.springframework.http.HttpStatus;

public class MediaAlreadyInLibraryException extends ApiException {

    public MediaAlreadyInLibraryException(Long mediaId) {
        super("Media with id " + mediaId + " already in library", HttpStatus.CONFLICT);
    }

}
