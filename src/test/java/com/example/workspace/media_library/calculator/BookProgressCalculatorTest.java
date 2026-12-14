package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.media.Book;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.UserMedia;
import com.example.workspace.media_library.model.progress.BookProgress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BookProgressCalculator")
class BookProgressCalculatorTest {

    private final BookProgressCalculator calculator = new BookProgressCalculator();

    private BookProgress progress(Integer currentPage, Integer totalPages) {
        BookProgress p = new BookProgress();
        p.setCurrentPage(currentPage);
        p.setTotalPages(totalPages);

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Book");
        book.setType(MediaType.BOOK);
        book.setPageCount(totalPages);

        UserMedia um = new UserMedia();
        um.setId(1L);
        um.setMedia(book);

        p.setUserMedia(um);

        return p;
    }

    @Test
    @DisplayName("returns 0 when totalPages is null")
    void returns0WhenTotalPagesNull() {
        BookProgress p = progress(100, null);
        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("returns 0 when totalPages is 0")
    void returns0WhenTotalPagesZero() {
        BookProgress p = progress(100, 0);
        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("returns 0 when currentPage is null")
    void returns0WhenCurrentPageNull() {
        BookProgress p = progress(null, 300);
        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("calculates correct percentage")
    void calculatesCorrectPercentage() {
        BookProgress p = progress(150, 300);
        assertThat(calculator.calculate(p)).isEqualTo(0.5);
    }

    @Test
    @DisplayName("caps at 1.0 when currentPage exceeds totalPages")
    void capsAt1() {
        BookProgress p = progress(400, 300);
        assertThat(calculator.calculate(p)).isEqualTo(1.0);
    }

    @Test
    @DisplayName("returns 0 when media is not a book")
    void returns0WhenNotBook() {
        BookProgress p = new BookProgress();
        p.setCurrentPage(100);
        p.setTotalPages(300);

        UserMedia um = new UserMedia();
        um.setId(1L);

        p.setUserMedia(um);

        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("returns BookProgress class as supported type")
    void returnsSupportedType() {
        assertThat(calculator.getSupportedType()).isEqualTo(BookProgress.class);
    }

}