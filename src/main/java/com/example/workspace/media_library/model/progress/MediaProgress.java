package com.example.workspace.media_library.model.progress;

import com.example.workspace.core.model.AuditableEntity;
import com.example.workspace.media_library.model.media.UserMedia;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "media_progress")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "progress_type", discriminatorType = DiscriminatorType.STRING)
public abstract class MediaProgress extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_media_id", nullable = false)
    private UserMedia userMedia;

    private LocalDate startedAt;
    private LocalDate finishedAt;

    public abstract ProgressType getType();
    public abstract double calculatePercent();

}
