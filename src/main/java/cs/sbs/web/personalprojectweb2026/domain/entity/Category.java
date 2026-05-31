package cs.sbs.web.personalprojectweb2026.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "categories", indexes = {
        @Index(name = "idx_category_user", columnList = "user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(length = 16)
    private String color;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
