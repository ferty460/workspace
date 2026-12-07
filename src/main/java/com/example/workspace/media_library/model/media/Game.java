package com.example.workspace.media_library.model.media;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("GAME")
@Table(name = "games")
public class Game extends Media {

    private String platform;
    private String developer;
    private Integer playtimeHours;

}
