package com.example.shop.controller;

import com.example.shop.dto.*;
import com.example.shop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service){this.service=service;}
    private boolean privileged(UserDetails user){
        return user.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")||a.getAuthority().equals("ROLE_MANAGER"));
    }
    @GetMapping @PreAuthorize("hasAnyRole('USER','ADMIN','MANAGER')")
    public List<OrderDto> list(@AuthenticationPrincipal UserDetails user){
        return privileged(user)?service.findAll():service.findByUsername(user.getUsername());
    }
    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('USER','ADMIN','MANAGER')")
    public OrderDto get(@PathVariable Long id,@AuthenticationPrincipal UserDetails user){
        return service.get(id,user.getUsername(),privileged(user));
    }
    @PostMapping @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderDto> create(@AuthenticationPrincipal UserDetails user,@Valid @RequestBody OrderRequest req){
        OrderDto result=service.createOrder(user.getUsername(),req);
        return ResponseEntity.created(URI.create("/api/orders/"+result.id())).body(result);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);return ResponseEntity.noContent().build();
    }
}
