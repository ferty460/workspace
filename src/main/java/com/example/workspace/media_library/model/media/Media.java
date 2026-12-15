package com.example.workspace.media_library.model.media;

import com.example.workspace.core.model.AuditableEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "media_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Media extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 4096)
    private String description;

    @Column(length = 2048)
    private String coverUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, insertable = false, updatable = false)
    private MediaType type;

}
