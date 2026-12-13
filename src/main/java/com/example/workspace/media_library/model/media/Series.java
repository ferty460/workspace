package com.example.workspace.media_library.model.media;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("SERIES")
@Table(name = "series")
public class Series extends Media implements WatchableMedia {

    private Integer seasonCount;
    private Integer episodeCount;

}
