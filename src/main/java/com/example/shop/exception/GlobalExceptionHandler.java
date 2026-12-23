package com.example.shop.exception;

import jakarta.persistence.EntityNotFoundException;
import io.jsonwebtoken.JwtException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String,String>> notFound(EntityNotFoundException ex){return response(HttpStatus.NOT_FOUND,ex.getMessage());}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> validation(MethodArgumentNotValidException ex){
        Map<String,String> errors=new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
    @ExceptionHandler({AuthenticationException.class,JwtException.class})
    public ResponseEntity<Map<String,String>> badCredentials(Exception ex){return response(HttpStatus.UNAUTHORIZED,"Identifiants ou token invalides");}
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String,String>> denied(AccessDeniedException ex){return response(HttpStatus.FORBIDDEN,"Permissions insuffisantes");}
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,String>> status(ResponseStatusException ex){
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("error",ex.getReason()==null?"Requête refusée":ex.getReason()));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> invalid(IllegalArgumentException ex){return response(HttpStatus.BAD_REQUEST,"Paramètre invalide");}
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String,String>> json(HttpMessageNotReadableException ex){return response(HttpStatus.BAD_REQUEST,"Corps JSON invalide");}
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,String>> conflict(DataIntegrityViolationException ex){
        return response(HttpStatus.CONFLICT,"Contrainte d'intégrité violée : valeur déjà utilisée ou ressource référencée");
    }
    private ResponseEntity<Map<String,String>> response(HttpStatus code,String message){return ResponseEntity.status(code).body(Map.of("error",message));}
}
