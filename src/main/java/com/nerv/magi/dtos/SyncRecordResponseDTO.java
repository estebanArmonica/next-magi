package com.nerv.magi.dtos;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SyncRecordResponseDTO {
    private String pilotId;
    private Integer syncRate;
    private LocalDateTime timestamp;
    private String status; // "ACTIVE", "ARCHIVED", etc.
}
