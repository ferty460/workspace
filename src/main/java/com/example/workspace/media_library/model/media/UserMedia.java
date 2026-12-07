package com.example.workspace.media_library.model.media;

import com.example.workspace.auth.model.User;
import com.example.workspace.core.model.AuditableEntity;
import com.example.workspace.media_library.model.progress.MediaProgress;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(
        name = "user_media",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_media_user_media", columnNames = {"user_id", "media_id"})
        },
        indexes = {
                @Index(name = "idx_user_media_user", columnList = "user_id"),
                @Index(name = "idx_user_media_media", columnList = "media_id"),
                @Index(name = "idx_user_media_status", columnList = "status")
        }
)
public class UserMedia extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MediaStatus status;

    @Min(1) @Max(10)
    private Integer rating;

    private boolean favorite;

    @OneToMany(mappedBy = "userMedia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MediaProgress> progressList;

}
