package com.example.workspace.media_library.model.media;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("MOVIE")
@Table(name = "movies")
public class Movie extends Media {

    private Integer durationMinutes;

}
