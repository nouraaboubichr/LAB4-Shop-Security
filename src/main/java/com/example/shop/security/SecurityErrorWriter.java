package com.example.shop.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Map;

@Component
public class SecurityErrorWriter {
    private final ObjectMapper mapper;
    public SecurityErrorWriter(ObjectMapper mapper){this.mapper=mapper;}
    public void write(HttpServletResponse response,int status,String error) throws IOException {
        response.setStatus(status);
        if(status==401) response.setHeader("WWW-Authenticate","Bearer");
        response.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(response.getOutputStream(), Map.of("status",status,"error",error));
    }
}
