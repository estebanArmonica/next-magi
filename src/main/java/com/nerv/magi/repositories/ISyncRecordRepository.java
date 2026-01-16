package com.nerv.magi.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nerv.magi.models.SyncRecord;

@Repository
public interface ISyncRecordRepository extends JpaRepository<SyncRecord, Long>{
    
}
