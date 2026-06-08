package com.clinic.config;

import com.clinic.config.security.JwtCookieAuthenticationFilter;
import com.clinic.config.security.JwtProvider;
import com.clinic.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomLoginSuccessHandler successHandler;
    private final JwtProvider jwtProvider; 

    public SecurityConfig(CustomUserDetailsService userDetailsService, 
                          CustomLoginSuccessHandler successHandler, 
                          JwtProvider jwtProvider) {
        this.userDetailsService = userDetailsService;
        this.successHandler = successHandler;
        this.jwtProvider = jwtProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Instantiate the custom execution filter that intercepts the HttpOnly browser authentication cookie
        JwtCookieAuthenticationFilter jwtFilter = new JwtCookieAuthenticationFilter(jwtProvider, userDetailsService);

        http
            
            .csrf(csrf -> csrf.disable())
            
            //dont allow cookies to store in server side
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            
            .authorizeHttpRequests(auth -> auth
              
                .requestMatchers(
                    "/", 
                    "/login", 
                    "/login-process", 
                    "/forgot-password", 
                    "/reset-password", 
                    "/css/**", 
                    "/js/**", 
                    "/images/**", 
                    "/error"
                ).permitAll()
                
              
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
               
                .requestMatchers("/patientsui/**", "/ui/emr-records/**")
                .hasAnyRole("ADMIN", "PHYSICIAN", "NURSE", "RECEPTIONIST") 
                
                
                .requestMatchers("/nurse/**", "/nurse/vitals/**").hasRole("NURSE")
                
                
                .requestMatchers("/provider/**").hasAnyRole("PHYSICIAN", "ADMIN")
                
               
                .requestMatchers("/receptionist/appointments").hasRole("RECEPTIONIST")
                
                .requestMatchers("/billing", "/billing.html").hasRole("BILLING_CLERK")
                
                
                .requestMatchers("/api/billing/**").hasRole("BILLING_CLERK")
                
                
                .requestMatchers("/ui/pharmacy/**", "/pharmacy/**").hasAnyRole("ADMIN", "PHARMACIST", "PHYSICIAN")
                
              
                .anyRequest().authenticated()
            )
            
            
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            
            
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(successHandler)
                .permitAll()
            )
            
            
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout")
                .deleteCookies("IJDES_AUTH_TOKEN")
                .invalidateHttpSession(true)
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
    	//Dao is bridge between java application and database for authentication
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        
      
        provider.setPasswordEncoder(passwordEncoder()); 
        
        return new ProviderManager(provider);
    }
}