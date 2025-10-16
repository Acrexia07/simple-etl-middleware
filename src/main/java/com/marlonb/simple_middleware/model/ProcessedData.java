package com.marlonb.simple_middleware.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "processed_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long marketShareId;
    private String branch;
    private Long individualSkuNo;
    private Long barcode;
    private String brand;
    private String itemGroup;
    private String itemDescription;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    @PrePersist
    protected void onCreate() {
        processedAt = LocalDateTime.now();
    }
}
