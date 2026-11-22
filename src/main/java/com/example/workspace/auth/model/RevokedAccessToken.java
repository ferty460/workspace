package com.example.workspace.auth.model;

import com.example.workspace.core.model.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "revoked_access_tokens")
@IdClass(RevokedAccessTokenId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RevokedAccessToken extends AuditableEntity {

    @Id
    private String jti;

    @Id
    private String issuer;

    @Column(nullable = false)
    private Instant expiresAt;

}