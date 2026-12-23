package com.example.shop.config;

import com.example.shop.security.*;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter filter;
    private final SecurityErrorWriter errors;
    public SecurityConfig(JwtAuthenticationFilter filter,SecurityErrorWriter errors){this.filter=filter;this.errors=errors;}
    @Bean public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
        return http.csrf(c->c.disable()).cors(c->c.configurationSource(corsConfigurationSource()))
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(f->f.disable()).httpBasic(b->b.disable())
            .exceptionHandling(e->e
                .authenticationEntryPoint((req,res,ex)->errors.write(res,401,"Authentification requise"))
                .accessDeniedHandler((req,res,ex)->errors.write(res,403,"Permissions insuffisantes")))
            .authorizeHttpRequests(a->a
                .requestMatchers(HttpMethod.OPTIONS,"/**").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/auth/register","/api/auth/login").permitAll()
                .requestMatchers("/api/auth/refresh").authenticated()
                .requestMatchers(HttpMethod.GET,"/api/products/**","/api/categories/**","/api/orders/**").hasAnyRole("USER","ADMIN","MANAGER")
                .requestMatchers(HttpMethod.POST,"/api/products").hasAnyRole("ADMIN","MANAGER")
                .requestMatchers(HttpMethod.PUT,"/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE,"/api/products/**").hasRole("ADMIN")
                .requestMatchers("/api/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,"/api/orders").hasRole("USER")
                .requestMatchers(HttpMethod.DELETE,"/api/orders/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .addFilterBefore(filter,UsernamePasswordAuthenticationFilter.class).build();
    }
    // Le filtre est enregistré uniquement dans la chaîne Spring Security.
    @Bean public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(){
        var registration=new FilterRegistrationBean<>(filter);registration.setEnabled(false);return registration;
    }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception{
        return cfg.getAuthenticationManager();
    }
    @Bean public CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration c=new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:3000","http://127.0.0.1:5500"));
        c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization","Content-Type","Accept"));
        c.setAllowCredentials(false);
        var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/**",c);return source;
    }
}
