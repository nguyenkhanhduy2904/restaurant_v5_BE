package com.nkduy.restaurant_application.complaint.entity;

import com.nkduy.restaurant_application.user.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
@Builder
@Getter
@Setter
@Entity
@Table(name = "complaint_result")
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResult {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JoinColumn
    private String id;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @Lob
    @Column(name = "note")
    private String note;

    @Size(max = 50)
    @NotNull
    @Column(name = "solution", nullable = false, length = 50)
    private String solution;

    @Column(name = "amount", precision = 10)
    private BigDecimal amount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "issued_by", nullable = false)
    private User issuedBy;


}