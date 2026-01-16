package com.nerv.magi.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "sync_records")
public class SyncRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sync")
    private Long id;

    @Column(name = "pilot_id", nullable = false)
    private String pilotId;

    @Column(name = "notes")
    private String notes;

    @Column(name = "recorded_by")
    private String recordedBy; // este es el email del operador

    @Column(name = "timestamp")
    private LocalDateTime timestamp;
    
}
