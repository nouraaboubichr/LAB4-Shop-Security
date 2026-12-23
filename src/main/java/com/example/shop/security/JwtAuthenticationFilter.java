package com.example.shop.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final UserDetailsService users;
    private final SecurityErrorWriter errors;
    public JwtAuthenticationFilter(JwtUtil util,CustomUserDetailsService users,SecurityErrorWriter errors){
        this.jwtUtil=util;this.users=users;this.errors=errors;
    }
    @Override protected boolean shouldNotFilter(HttpServletRequest req){
        String path=req.getServletPath();
        return "/api/auth/login".equals(path)||"/api/auth/register".equals(path)||"OPTIONS".equals(req.getMethod());
    }
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
        String header=req.getHeader("Authorization");
        if(header!=null && header.startsWith("Bearer ")){
            try{
                String subject=jwtUtil.extractUsername(header.substring(7));
                UserDetails user=users.loadUserByUsername(subject);
                // Les droits effectifs proviennent de la base, pas du claim role.
                var authentication=new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                var context=SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);SecurityContextHolder.setContext(context);
            }catch(JwtException|IllegalArgumentException|UsernameNotFoundException e){
                SecurityContextHolder.clearContext();errors.write(res,401,"Token invalide ou expiré");return;
            }
        }else if(header!=null){
            errors.write(res,401,"Authorization: Bearer requis");return;
        }
        chain.doFilter(req,res);
    }
}
