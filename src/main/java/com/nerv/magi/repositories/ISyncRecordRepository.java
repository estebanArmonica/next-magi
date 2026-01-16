package com.nerv.magi.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import com.nerv.magi.models.SyncRecord;

@Repository
public interface ISyncRecordRepository extends JpaRepository<SyncRecord, Long>{
    // Buscar el último registro de un piloto
    Optional<SyncRecord> findTopByPilotIdOrderByTimestampDesc(String pilotId);
    
    // Historial con paginación
    Page<SyncRecord> findByPilotIdOrderByTimestampDesc(String pilotId, Pageable pageable);
    
    // Contar registros por piloto
    long countByPilotId(String pilotId);
}
