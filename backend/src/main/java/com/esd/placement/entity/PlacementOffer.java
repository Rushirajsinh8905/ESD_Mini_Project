package com.esd.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Placement")
@Getter @Setter @NoArgsConstructor
public class PlacementOffer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisation_id", nullable = false)
    private Organisation organisation;

    @Column(nullable = false, length = 160)
    private String profile;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer intake;

    @Column(name = "minimum_grade", nullable = false, precision = 4, scale = 2)
    private BigDecimal minimumGrade;

    @Column(nullable = false)
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OfferStatus status;

    @Version
    private Long version;

    @OneToMany(mappedBy = "offer", fetch = FetchType.LAZY)
    private List<PlacementFilter> filters = new ArrayList<>();
}
