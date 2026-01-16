package com.nerv.magi.services;

import com.nerv.magi.dtos.LoginRequestDTO;
import com.nerv.magi.dtos.LoginResponseDTO;
import com.nerv.magi.dtos.SyncRecordRequestDTO;
import com.nerv.magi.dtos.SyncRecordResponseDTO;
import com.nerv.magi.dtos.SyncHistoryResponseDTO;
import com.nerv.magi.models.Operator;
import com.nerv.magi.models.SyncRecord;

import java.util.List;

public interface IOperatorService {
    // ============ AUTENTICACIÓN ============
    
    /**
     * Autentica un operador y genera un token JWT
     * 
     * @param loginRequest DTO con email y password
     * @return LoginResponseDTO con token, clearance y pilotId
     * @throws AuthenticationException si las credenciales son inválidas
     */
    LoginResponseDTO authenticateOperator(LoginRequestDTO loginRequest);
    
    /**
     * Valida un token JWT
     * 
     * @param token Token JWT a validar
     * @return true si el token es válido, false en caso contrario
     */
    boolean validateToken(String token);
    
    /**
     * Obtiene el operador actual basado en el token JWT
     * 
     * @param token Token JWT
     * @return Operador autenticado
     */
    Operator getCurrentOperator(String token);
    
    
    // ============ SISTEMA DE SINCRONIZACIÓN ============
    
    /**
     * Obtiene el índice de sincronización actual de un piloto
     * 
     * @param pilotId ID del piloto
     * @param requesterEmail Email del operador que realiza la consulta
     * @param requesterClearance Clearance del operador (COMMANDER/OPERATOR)
     * @return SyncRecordResponseDTO con datos de sincronización
     * @throws AccessDeniedException si el OPERATOR intenta acceder a un piloto que no es el suyo
     */
    SyncRecordResponseDTO getSyncRate(String pilotId, String requesterEmail, String requesterClearance);
    
    /**
     * Registra un nuevo índice de sincronización
     * SOLO accesible para COMMANDER
     * 
     * @param syncRequest DTO con datos del registro
     * @param recordedBy Email del COMMANDER que registra
     * @return SyncRecordResponseDTO con confirmación
     * @throws AccessDeniedException si no es COMMANDER
     */
    SyncRecordResponseDTO recordSyncRate(SyncRecordRequestDTO syncRequest, String recordedBy);
    
    /**
     * Obtiene el historial de sincronización de un piloto
     * 
     * @param pilotId ID del piloto
     * @param requesterEmail Email del operador que consulta
     * @param requesterClearance Clearance del operador
     * @param page Número de página (para paginación)
     * @param size Tamaño de página (para paginación)
     * @return Lista de registros históricos con paginación
     * @throws AccessDeniedException si el OPERATOR intenta acceder a un piloto que no es el suyo
     */
    SyncHistoryResponseDTO getSyncHistory(String pilotId, String requesterEmail, 
                                         String requesterClearance, int page, int size);
    
    
    // ============ VALIDACIÓN DE ACCESO ============
    
    /**
     * Valida si un operador tiene acceso a los datos de un piloto específico
     * - COMMANDER: siempre tiene acceso
     * - OPERATOR: solo tiene acceso a su propio pilotId
     * 
     * @param pilotId ID del piloto a acceder
     * @param operator Operador que intenta acceder
     * @return true si tiene acceso, false en caso contrario
     */
    boolean validateAccess(String pilotId, Operator operator);
    
    /**
     * Valida si un operador tiene un clearance específico
     * 
     * @param operatorEmail Email del operador
     * @param requiredClearance Clearance requerido (COMMANDER/OPERATOR)
     * @return true si tiene el clearance requerido
     */
    boolean hasClearance(String operatorEmail, String requiredClearance);

}
