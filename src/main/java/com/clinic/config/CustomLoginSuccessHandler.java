package com.clinic.config;

import com.clinic.config.security.JwtProvider;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    private final JwtProvider jwtProvider; //class that generates JWT tokens

    public CustomLoginSuccessHandler(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        
        String username = authentication.getName();
        
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

       
        String token = jwtProvider.generateToken(username, role);

       
        Cookie jwtCookie = new Cookie("IJDES_AUTH_TOKEN", token);
        jwtCookie.setHttpOnly(true);  
        jwtCookie.setSecure(true);     
        jwtCookie.setPath("/");        
        jwtCookie.setMaxAge(86400);    //24 hours (in seconds)

       
        response.addCookie(jwtCookie);

     
       
        if (role.equals("ROLE_ADMIN")) {
            response.sendRedirect("/admin/dashboard");
        } else if (role.equals("ROLE_RECEPTIONIST")) {
            response.sendRedirect("/patientsui/list"); 
        }
        else if (role.equals("ROLE_NURSE")) {
        
            response.sendRedirect("/nurse/desk");
        
        }
        else if (role.equals("ROLE_PHYSICIAN")) {
            
            response.sendRedirect("/provider/desk"); 
        }
 
        else if (role.equals("ROLE_PHARMACIST")) {
            response.sendRedirect("/ui/pharmacy/prescriptions");
        }
        else if (role.equals("ROLE_BILLING_CLERK")) {
            response.sendRedirect("/billing");
        }     
        else {
            response.sendRedirect("/");
        }
    }
}