package com.nerv.magi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import com.nerv.magi.models.Operator;
import com.nerv.magi.repositories.IOperatorRepository;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

@Component
public class JwtGenerador {

    @Autowired
    private IOperatorRepository operatorRepository;
    
    public String generarToken(Authentication authentication){

        String email = authentication.getName();
        Date tiempoActual = new Date();
        Date expiracionToken = new Date(tiempoActual.getTime() + ConstanteSeguridad.JWT_EXPIRATION_TOKEN);

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        List<String> roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // Como Authentication no tiene pilotId, necesitamos extraerlo del UserDetails
        String pilotId = ""; // Inicializamos vacío

            // Si el principal es un User de Spring, no tiene pilotId
            // Necesitamos buscar el Operator en la base de datos
            if (authentication.getPrincipal() instanceof User) {
                // Buscamos el operator por email para obtener su pilotId
                Operator operator = operatorRepository.findByEmail(email).orElse(null);
                if (operator != null) {
                    pilotId = operator.getPilotId() != null ? operator.getPilotId() : "";
                }
            }

        // creamos el token con clearance y pilotId
        String token = Jwts.builder()
                .setSubject(email)
                .addClaims(Map.of(
                    "clearance", roles.get(0).replace("ROLE_", ""), // Quitamos "ROLE_" si existe
                    "pilotId", pilotId != null ? pilotId : ""
                ))
                .setIssuedAt(tiempoActual)
                .setExpiration(expiracionToken)
                .signWith(ConstanteSeguridad.JWT_FIRMA)
                .compact();
        return token;

    }

    // método para extraer un username apartir de un token
    public String obtenerUsernameDeJwt(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(ConstanteSeguridad.JWT_FIRMA)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    // método para obtener el clearance del token
    public String obtenerClearanceDeJwt(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(ConstanteSeguridad.JWT_FIRMA)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("clearance", String.class);
    }

    // método para obtener el pilotId del token
    public String obtenerPilotIdDeJwt(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(ConstanteSeguridad.JWT_FIRMA)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("pilotId", String.class);
    }

    // método para validar el token
    public Boolean validarToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(ConstanteSeguridad.JWT_FIRMA)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            throw new AuthenticationCredentialsNotFoundException("Jwt ah expirado o esta incorrecto: " + e.getMessage());
        }
    }
}
