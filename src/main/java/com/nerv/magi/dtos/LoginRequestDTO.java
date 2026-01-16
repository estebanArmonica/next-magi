package com.nerv.magi.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO  {
    @Email(message = "Email debe ser válido")
    @NotBlank(message = "Email es requerido")
    private String email;
    
    @NotBlank(message = "Password es requerido")
    private String password;
}
