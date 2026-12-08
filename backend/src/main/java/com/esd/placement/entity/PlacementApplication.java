package com.esd.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Placement_Student", uniqueConstraints = @UniqueConstraint(
        name = "uq_placement_student", columnNames = {"placement_id", "student_id"}))
@Getter @Setter @NoArgsConstructor
public class PlacementApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "placement_id", nullable = false)
    private PlacementOffer offer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "cv_application", nullable = false, length = 600)
    private String resumeUrl;

    @Column(name = "about", nullable = false, length = 2000)
    private String statement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(length = 1000)
    private String comments;

    @Column(name = "applied_at", nullable = false)
    private LocalDateTime appliedAt;

    @Version
    private Long version;
}
