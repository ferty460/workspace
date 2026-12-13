package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.media.Book;
import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.progress.BookProgress;
import org.springframework.stereotype.Component;

@Component
public class BookProgressCalculator implements ProgressCalculator<BookProgress> {

    @Override
    public double calculate(BookProgress progress) {
        Media media = progress.getUserMedia().getMedia();
        if (!(media instanceof Book book)) {
            return 0;
        }

        Integer totalPages = book.getPageCount();
        if (totalPages == null || totalPages == 0 || progress.getCurrentPage() == null) {
            return 0;
        }

        return Math.min(1.0, (double) progress.getCurrentPage() / totalPages);
    }

    @Override
    public Class<BookProgress> getSupportedType() {
        return BookProgress.class;
    }

}