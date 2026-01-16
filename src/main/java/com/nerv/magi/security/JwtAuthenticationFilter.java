package com.nerv.magi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter{

    @Autowired
    private CustomUsersDetailsService customUsersDetailsService;
    
    @Autowired
    private JwtGenerador jwtGenerador;

      /*
     * Con el siguiente método extraeremos  el token JWT de la cabecera de nuestra petición Http("Authorization")
     * luego lo validaremos y finalmente se retornará
     */
    private String obtenerTokenSolicitud(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if(StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")){
            /*
             * Aca si se encuentra el token JWT, se devuelve una subcadena de "bearerToken"
             * que comienza después de los primeros 7 caracteres hasta el final de la cadena
             */
            return bearerToken.substring(7, bearerToken.length());
        }
        return null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)throws ServletException, IOException {
         // ontenemos los datos del token mediante el método realizado
        String token = obtenerTokenSolicitud(request);

        // validamos los datos del token
        if(StringUtils.hasText(token) && jwtGenerador.validarToken(token)){
            String username = jwtGenerador.obtenerUsernameDeJwt(token);
            
            UserDetails userDetails = customUsersDetailsService.loadUserByUsername(username);
            
            // **SIMPLEMENTE CREAMOS LA AUTHENTICATION SIN VERIFICAR ROLES**
            // Spring Security verificará los roles después cuando se acceda a los endpoints
            UsernamePasswordAuthenticationToken authenticationToken = 
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
        // permitimos que la solicitud continue hacia el siguiente filtro en la cadena de filtros
        filterChain.doFilter(request, response);
    }
    
}
