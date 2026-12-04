package com.example.workspace.finance.model;

import com.example.workspace.auth.model.User;
import com.example.workspace.core.model.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "categories",
        indexes = { @Index(name = "idx_categories_owner", columnList = "owner_id") },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_categories_owner_name_type", columnNames = {"owner_id", "name", "type"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OperationCategory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OperationType type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

}