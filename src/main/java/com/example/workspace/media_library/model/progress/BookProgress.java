package com.example.workspace.media_library.model.progress;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("BOOK")
public class BookProgress extends MediaProgress {

    @Min(0)
    private Integer currentPage;

    @Min(1)
    private Integer totalPages;

    @Override
    public ProgressType getType() { return ProgressType.BOOK; }

    @Override
    public double calculatePercent() {
        if (totalPages == null || totalPages == 0 || currentPage == null) return 0;

        return Math.min(1.0, (double) currentPage / totalPages);
    }

}
