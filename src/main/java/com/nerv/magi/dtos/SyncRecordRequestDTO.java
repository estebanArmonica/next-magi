package com.nerv.magi.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SyncRecordRequestDTO  {
    @NotBlank(message = "pilotId es requerido")
    private String pilotId;
    
    @NotNull(message = "syncRate es requerido")
    @Min(value = 0, message = "syncRate mínimo es 0")
    @Max(value = 100, message = "syncRate máximo es 100")
    private Integer syncRate;
    
    private String notes;
}
