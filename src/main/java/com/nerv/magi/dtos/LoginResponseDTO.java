package com.nerv.magi.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponseDTO {
    private String token;
    private String clearance; // COMMANDER u OPERATOR
    private String pilotId; // null para COMMANDER, "PILOT-003" para OPERATOR
    private Long expiresIn; // Tiempo en milisegundos (86400000 = 24 horas)
}
