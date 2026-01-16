package com.nerv.magi.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nerv.magi.dtos.SyncHistoryResponseDTO;
import com.nerv.magi.dtos.SyncRecordRequestDTO;
import com.nerv.magi.dtos.SyncRecordResponseDTO;
import com.nerv.magi.models.Operator;
import com.nerv.magi.services.IOperatorService;
import org.springframework.security.access.AccessDeniedException;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sync")
@Tag(name = "Authentication", description = "Controlador de Syncs")
@CrossOrigin(methods = {RequestMethod.POST, RequestMethod.GET})
public class SyncController {
    
    @Autowired
    private IOperatorService operatorService;

    @GetMapping("/{pilotId}")
    public ResponseEntity<?> getSyncRate(
            @PathVariable String pilotId,
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            // Extraer token
            String token = extractToken(authorizationHeader);
            
            // Obtener operador actual
            Operator operator = operatorService.getCurrentOperator(token);
            
            // Obtener datos de sincronización
            SyncRecordResponseDTO response = operatorService.getSyncRate(
                    pilotId, 
                    operator.getEmail(), 
                    operator.getClearance()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Acceso denegado", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error interno", e.getMessage()));
        }
    }

    /**
     * Registrar nuevo índice de sincronización
     * POST /api/sync/record
     * Headers: Authorization: Bearer {token}
     * Body: {pilotId, syncRate, notes}
     * Response: confirmación de registro
     * Solo accesible para COMMANDER
     */
    @PostMapping("/record")
    public ResponseEntity<?> recordSyncRate(
            @Valid @RequestBody SyncRecordRequestDTO syncRequest,
            @RequestHeader("Authorization") String authorizationHeader) {
        
        try {
            // Extraer token
            String token = extractToken(authorizationHeader);
            
            // Obtener operador actual
            Operator operator = operatorService.getCurrentOperator(token);
            
            // Registrar sincronización
            SyncRecordResponseDTO response = operatorService.recordSyncRate(
                    syncRequest, 
                    operator.getEmail()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(createSuccessResponse("Registro creado exitosamente", response));
            
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Acceso denegado", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Datos inválidos", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error interno", e.getMessage()));
        }
    }

    /**
     * Obtener historial de sincronización con paginación
     * GET /api/sync/history/{pilotId}
     * Headers: Authorization: Bearer {token}
     * Response: lista de registros históricos con paginación
     * 
     * @param page Número de página (por defecto 0)
     * @param size Tamaño de página (por defecto 20, máximo 100)
     */
    @GetMapping("/history/{pilotId}")
    public ResponseEntity<?> getSyncHistory(
            @PathVariable String pilotId,
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            // Validar parámetros de paginación
            if (page < 0) page = 0;
            if (size <= 0) size = 20;
            if (size > 100) size = 100;
            
            // Extraer token
            String token = extractToken(authorizationHeader);
            
            // Obtener operador actual
            Operator operator = operatorService.getCurrentOperator(token);
            
            // Obtener historial
            SyncHistoryResponseDTO response = operatorService.getSyncHistory(
                    pilotId,
                    operator.getEmail(),
                    operator.getClearance(),
                    page,
                    size
            );
            
            return ResponseEntity.ok(response);
            
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Acceso denegado", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error interno", e.getMessage()));
        }
    }

    /**
     * Método auxiliar para extraer token del header Authorization
     */
    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Formato de autorización inválido. Debe ser: Bearer {token}");
        }
        return authorizationHeader.substring(7);
    }

    /**
     * Método auxiliar para crear respuestas de error consistentes
     */
    private Map<String, Object> createErrorResponse(String error, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", error);
        response.put("message", message);
        response.put("timestamp", java.time.LocalDateTime.now());
        return response;
    }

    /**
     * Método auxiliar para crear respuestas de éxito consistentes
     */
    private Map<String, Object> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", java.time.LocalDateTime.now());
        return response;
    }
}
