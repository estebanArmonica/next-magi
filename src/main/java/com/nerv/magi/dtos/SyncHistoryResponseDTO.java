package com.nerv.magi.dtos;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SyncHistoryResponseDTO {
    private List<SyncRecordResponseDTO> records;
    private int currentPage;
    private int totalPages;
    private long totalRecords;
}
