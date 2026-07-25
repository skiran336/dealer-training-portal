package com.dealertraining.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"employee_id", "course_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    private int progressPercent = 0;

    @Enumerated(EnumType.STRING)
    private Status status = Status.IN_PROGRESS;

    private Instant enrolledAt = Instant.now();
    private Instant completedAt;

    public enum Status {
        IN_PROGRESS, COMPLETED
    }
}
