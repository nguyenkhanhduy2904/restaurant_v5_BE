package com.nkduy.restaurant_application.user.entity;

import com.nkduy.restaurant_application.branch.entity.Branch;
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
@Table(name = "staff_branch")
@NoArgsConstructor
@AllArgsConstructor
public class StaffBranch {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    private User staff;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Size(max = 50)
    @Builder.Default
    @Column(name = "status", nullable = false, length = 50)
    private String status = "ACTIVE";


}