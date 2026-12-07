package com.example.workspace.media_library.model.media;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("BOOK")
@Table(name = "books")
public class Book extends Media {

    private String author;
    private String isbn;
    private Integer pageCount;

}
