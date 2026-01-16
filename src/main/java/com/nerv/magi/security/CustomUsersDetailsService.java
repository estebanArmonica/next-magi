package com.nerv.magi.security;

import java.util.Collection;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.nerv.magi.models.Operator;
import com.nerv.magi.repositories.IOperatorRepository;

@Service
public class CustomUsersDetailsService implements UserDetailsService {
    
    private IOperatorRepository operatorRepo;

    @Autowired
    public CustomUsersDetailsService(IOperatorRepository operatorRepo) {
        this.operatorRepo = operatorRepo;
    }

    public Collection<GrantedAuthority> mapClearanceAuthorities(String clearance) {
        // definimos como mapear las authoridades
        String role = "ROLE_" + clearance;
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // realizamos la busqueda del email
        Operator operator = operatorRepo.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Operator no encontrado con email: " + email));

                    // creamos el user 
                    return new User(
                        operator.getEmail(),
                        operator.getPassword(),
                        mapClearanceAuthorities(operator.getClearance()) // authoridad
                    );
    }
}
