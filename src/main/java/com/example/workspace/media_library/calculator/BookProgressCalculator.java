package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.BookProgress;
import org.springframework.stereotype.Component;

@Component
public class BookProgressCalculator implements ProgressCalculator<BookProgress> {

    @Override
    public double calculate(BookProgress progress) {
        if (progress.getTotalPages() == null || progress.getTotalPages() == 0 || progress.getCurrentPage() == null) {
            return 0;
        }

        return Math.min(1.0, (double) progress.getCurrentPage() / progress.getTotalPages());
    }

    @Override
    public Class<BookProgress> getSupportedType() {
        return BookProgress.class;
    }

}