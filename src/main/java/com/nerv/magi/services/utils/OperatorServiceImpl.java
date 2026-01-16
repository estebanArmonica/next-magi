package com.nerv.magi.services.utils;

import com.nerv.magi.dtos.LoginRequestDTO;
import com.nerv.magi.dtos.LoginResponseDTO;
import com.nerv.magi.dtos.SyncHistoryResponseDTO;
import com.nerv.magi.dtos.SyncRecordRequestDTO;
import com.nerv.magi.dtos.SyncRecordResponseDTO;
import com.nerv.magi.models.Operator;
import com.nerv.magi.models.SyncRecord;
import com.nerv.magi.repositories.IOperatorRepository;
import com.nerv.magi.repositories.ISyncRecordRepository;
import com.nerv.magi.security.JwtGenerador;
import com.nerv.magi.services.IOperatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
public class OperatorServiceImpl implements IOperatorService{

    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtGenerador jwtGenerador;
    
    @Autowired
    private IOperatorRepository operatorRepository;
    
    @Autowired
    private ISyncRecordRepository syncRecordRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;


    @Override
    public LoginResponseDTO authenticateOperator(LoginRequestDTO loginRequest) {
        try {
            // Autenticar con Spring Security
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(), 
                    loginRequest.getPassword()
                )
            );
            
            // Generar token JWT
            String token = jwtGenerador.generarToken(authentication);
            
            // Obtener operador para clearance y pilotId
            Operator operator = operatorRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new AuthenticationException("Operador no encontrado") {});
            
            // Crear respuesta según el PDF
            LoginResponseDTO response = new LoginResponseDTO();
            response.setToken(token);
            response.setClearance(operator.getClearance());
            response.setPilotId(operator.getPilotId());
            response.setExpiresIn(86400000L); // 24 horas en ms
            
            return response;
            
        } catch (AuthenticationException e) {
            throw new AuthenticationException("Credenciales inválidas") {};
        }
    }

    @Override
    public boolean validateToken(String token) {
        try {
            return jwtGenerador.validarToken(token);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Operator getCurrentOperator(String token) {
        if (!validateToken(token)) {
            throw new AccessDeniedException("Token inválido o expirado");
        }
        
        try {
            // Obtener email del token
            String email = jwtGenerador.obtenerUsernameDeJwt(token);
            
            // Buscar operador en la base de datos
            return operatorRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Operador no encontrado"));
            
        } catch (Exception e) {
            throw new AccessDeniedException("Error al obtener operador del token: " + e.getMessage());
        }
    }

    @Override
    public SyncRecordResponseDTO getSyncRate(String pilotId, String requesterEmail, String requesterClearance) {
        // Validar acceso
        Operator operator = operatorRepository.findByEmail(requesterEmail)
            .orElseThrow(() -> new AccessDeniedException("Operador no encontrado"));
        
        if (!validateAccess(pilotId, operator)) {
            throw new AccessDeniedException("Acceso denegado a datos del piloto: " + pilotId);
        }
        
        // Buscar el último registro del piloto
        SyncRecord latestRecord = syncRecordRepository.findTopByPilotIdOrderByTimestampDesc(pilotId)
            .orElseThrow(() -> new RuntimeException("No se encontraron registros para el piloto: " + pilotId));
        
        // Convertir a DTO
        return convertToSyncRecordResponseDTO(latestRecord);
    }


    @Override
    public SyncRecordResponseDTO recordSyncRate(SyncRecordRequestDTO syncRequest, String recordedBy) {
        // Validar que el recordedBy es COMMANDER
        Operator commander = operatorRepository.findByEmail(recordedBy)
            .orElseThrow(() -> new AccessDeniedException("Operador no encontrado"));
        
        if (!"COMMANDER".equals(commander.getClearance())) {
            throw new AccessDeniedException("Solo COMMANDER puede registrar sincronizaciones");
        }
        
        // Validar que el syncRate esté entre 0 y 100
        if (syncRequest.getSyncRate() < 0 || syncRequest.getSyncRate() > 100) {
            throw new IllegalArgumentException("syncRate debe estar entre 0 y 100");
        }
        
        // Crear nuevo registro
        SyncRecord newRecord = new SyncRecord();
        newRecord.setPilotId(syncRequest.getPilotId());
        newRecord.setNotes(syncRequest.getNotes());
        newRecord.setRecordedBy(recordedBy);
        newRecord.setTimestamp(LocalDateTime.now());
        
        SyncRecord savedRecord = syncRecordRepository.save(newRecord);
        
        // Registrar en logs (opcional)
        System.out.println("[SYNC_RECORD] Piloto: " + syncRequest.getPilotId() + 
                          ", Rate: " + syncRequest.getSyncRate() + 
                          ", Registrado por: " + recordedBy);
        
        return convertToSyncRecordResponseDTO(savedRecord);
    }


    @Override
    public SyncHistoryResponseDTO getSyncHistory(String pilotId, String requesterEmail, 
                                                String requesterClearance, int page, int size) {
        // Validar parámetros de paginación
        if (page < 0) {
            throw new IllegalArgumentException("El número de página no puede ser negativo");
        }
        if (size <= 0 || size > 100) {
            size = 20; // Valor por defecto
        }
        
        // Validar acceso
        Operator operator = operatorRepository.findByEmail(requesterEmail)
            .orElseThrow(() -> new AccessDeniedException("Operador no encontrado"));
        
        if (!validateAccess(pilotId, operator)) {
            throw new AccessDeniedException("Acceso denegado a historial del piloto: " + pilotId);
        }
        
        // Paginación
        Pageable pageable = PageRequest.of(page, size);
        Page<SyncRecord> recordsPage = syncRecordRepository.findByPilotIdOrderByTimestampDesc(pilotId, pageable);
        
        // Convertir a DTO
        SyncHistoryResponseDTO response = new SyncHistoryResponseDTO();
        response.setRecords(recordsPage.getContent().stream()
            .map(this::convertToSyncRecordResponseDTO)
            .collect(Collectors.toList()));
        response.setCurrentPage(page);
        response.setTotalPages(recordsPage.getTotalPages());
        response.setTotalRecords(recordsPage.getTotalElements());
        
        return response;
    }

    @Override
    public boolean validateAccess(String pilotId, Operator operator) {
        if (operator == null) {
            return false;
        }
        
        // COMMANDER tiene acceso total
        if ("COMMANDER".equals(operator.getClearance())) {
            return true;
        }
        
        // OPERATOR solo accede a su propio pilotId
        if ("OPERATOR".equals(operator.getClearance())) {
            return pilotId != null && pilotId.equals(operator.getPilotId());
        }
        
        return false;
    }

    @Override
    public boolean hasClearance(String operatorEmail, String requiredClearance) {
        if (operatorEmail == null || requiredClearance == null) {
            return false;
        }
        
        Operator operator = operatorRepository.findByEmail(operatorEmail)
            .orElseThrow(() -> new AccessDeniedException("Operador no encontrado"));
        
        // COMMANDER tiene todos los permisos
        if ("COMMANDER".equals(operator.getClearance())) {
            return true;
        }
        
        // OPERATOR solo tiene acceso a OPERATOR
        if ("OPERATOR".equals(requiredClearance) && "OPERATOR".equals(operator.getClearance())) {
            return true;
        }
        
        return false;
    }

    private SyncRecordResponseDTO convertToSyncRecordResponseDTO(SyncRecord record) {
        SyncRecordResponseDTO dto = new SyncRecordResponseDTO();
        dto.setPilotId(record.getPilotId());
        dto.setTimestamp(record.getTimestamp());
        dto.setStatus("ACTIVE"); // Podría basarse en alguna lógica de negocio
        return dto;
    }
    
}
