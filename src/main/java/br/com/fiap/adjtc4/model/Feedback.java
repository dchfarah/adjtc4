package br.com.fiap.adjtc4.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "feedbacks")
public class Feedback extends PanacheEntity {

    @Column(nullable = false, length = 1000)
    public String description;

    @Column(nullable = false)
    public int rating;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public Urgency urgency;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    public OffsetDateTime createdAt;

    public Feedback() {
    }

    public static Feedback create(String description, int rating, Urgency urgency) {
        Feedback feedback = new Feedback();
        feedback.description = description;
        feedback.rating = rating;
        feedback.urgency = urgency;
        feedback.createdAt = OffsetDateTime.now();
        return feedback;
    }
}