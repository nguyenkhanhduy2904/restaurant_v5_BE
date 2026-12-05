package com.nkduy.restaurant_application.complaint.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
@Builder
@Getter
@Setter
@Entity
@Table(name = "complaint_evident")
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintEvident {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @NotNull
    @Lob
    @Column(name = "object_key", nullable = false)
    private String objectKey;


}