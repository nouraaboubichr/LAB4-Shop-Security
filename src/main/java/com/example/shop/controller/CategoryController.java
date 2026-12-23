package com.example.shop.controller;

import com.example.shop.dto.*;
import com.example.shop.service.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController @RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;
    private final ProductService productService;
    public CategoryController(CategoryService service,ProductService productService){this.service=service;this.productService=productService;}
    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDto> create(@Valid @RequestBody CategoryDto dto){
        CategoryDto c=service.create(dto);return ResponseEntity.created(URI.create("/api/categories/"+c.id())).body(c);
    }
    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('USER','ADMIN','MANAGER')")
    public CategoryDto get(@PathVariable Long id){return service.getById(id);}
    @GetMapping @PreAuthorize("hasAnyRole('USER','ADMIN','MANAGER')")
    public List<CategoryDto> list(){return service.findAll();}
    @GetMapping("/{id}/products") @PreAuthorize("hasAnyRole('USER','ADMIN','MANAGER')")
    public List<ProductDto> products(@PathVariable Long id){return productService.byCategory(id);}
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public CategoryDto update(@PathVariable Long id,@Valid @RequestBody CategoryDto dto){return service.update(id,dto);}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
