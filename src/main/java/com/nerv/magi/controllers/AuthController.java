package com.nerv.magi.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.nerv.magi.dtos.LoginRequestDTO;
import com.nerv.magi.dtos.LoginResponseDTO;
import com.nerv.magi.repositories.IOperatorRepository;
import com.nerv.magi.security.JwtGenerador;
import com.nerv.magi.services.IOperatorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/auth/")
@Tag(name = "Authentication", description = "Controlador de Autenticaciones")
@CrossOrigin(methods = RequestMethod.POST)
public class AuthController {

    private IOperatorService operatorService;

    @Autowired
    public AuthController(IOperatorService operatorService) {
        this.operatorService = operatorService;
    }

    // authentificacion
    @PostMapping("login")
    @Operation(
            summary = "Login Usuario",
            description = "Autenticación que retorna el token del usuario.",
            tags = {"Authentication"},
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Autenticacion requiere de un email y password",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LoginRequestDTO.class)
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Autenticacion exitosa",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = LoginRequestDTO.class)
                            )
                    )
            }
    )
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        try {
            LoginResponseDTO response = operatorService.authenticateOperator(loginRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("{\"error\": \"Credenciales inválidas\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
}
