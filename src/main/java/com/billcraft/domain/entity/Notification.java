package com.billcraft.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Long invoiceId;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String channel; // EMAIL, SMS, WHATSAPP
    private String status;  // PENDING, SENT, FAILED

    private LocalDateTime sentAt;
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); }
}
