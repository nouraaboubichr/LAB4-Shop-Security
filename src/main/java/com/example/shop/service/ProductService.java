package com.example.shop.service;

import com.example.shop.dto.ProductDto;
import com.example.shop.entity.*;
import com.example.shop.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    public ProductService(ProductRepository productRepo, CategoryRepository categoryRepo) {
        this.productRepo = productRepo; this.categoryRepo = categoryRepo;
    }
    @Transactional
    public ProductDto create(ProductDto dto) {
        Category cat = category(dto.categoryId());
        return toDto(productRepo.save(new Product(null, dto.name(), dto.price(), cat)));
    }
    public ProductDto getById(Long id) { return toDto(product(id)); }
    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product p = product(id);
        p.setName(dto.name()); p.setPrice(dto.price()); p.setCategory(category(dto.categoryId()));
        return toDto(productRepo.save(p));
    }
    @Transactional
    public void delete(Long id) { productRepo.delete(product(id)); }
    public Page<ProductDto> findAll(Pageable pageable) { return productRepo.findAll(pageable).map(this::toDto); }
    public List<ProductDto> search(String keyword) {
        return productRepo.findByNameContainingIgnoreCase(keyword).stream().map(this::toDto).toList();
    }
    public List<ProductDto> byCategory(Long id) {
        category(id);
        return productRepo.findByCategoryId(id).stream().map(this::toDto).toList();
    }
    private Product product(Long id) {
        return productRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Produit introuvable : " + id));
    }
    private Category category(Long id) {
        return categoryRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Catégorie introuvable : " + id));
    }
    private ProductDto toDto(Product p) { return new ProductDto(p.getId(), p.getName(), p.getPrice(), p.getCategory().getId()); }
}
