package com.nkduy.restaurant_application.user.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
@Builder
@Getter
@Setter
@Entity
@Table(name = "otp")
@NoArgsConstructor
@AllArgsConstructor
public class Otp {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Size(max = 50)
    @NotNull
    @Column(name = "otp", nullable = false, length = 50)
    private String otp;

    @Size(max = 50)
    @NotNull
    @Column(name = "purpose", nullable = false, length = 50)
    private String purpose;

    @NotNull
    @Column(name = "expired_at", nullable = false)
    private Instant expiredAt;
    @Builder.Default
    @NotNull
    @Column(name = "consumed", nullable = false)
    private Boolean consumed = false;


}