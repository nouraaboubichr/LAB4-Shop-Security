package com.example.shop.service;

import com.example.shop.dto.CategoryDto;
import com.example.shop.entity.Category;
import com.example.shop.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepo;
    public CategoryService(CategoryRepository categoryRepo) { this.categoryRepo = categoryRepo; }
    @Transactional
    public CategoryDto create(CategoryDto dto) {
        return toDto(categoryRepo.save(new Category(null, dto.name())));
    }
    public CategoryDto getById(Long id) {
        return toDto(categoryRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Catégorie introuvable : " + id)));
    }
    public List<CategoryDto> findAll() {
        return categoryRepo.findAll(Sort.by("id")).stream().map(this::toDto).toList();
    }
    @Transactional
    public CategoryDto update(Long id, CategoryDto dto) {
        Category c=categoryRepo.findById(id).orElseThrow(()->new EntityNotFoundException("Catégorie introuvable : "+id));
        c.setName(dto.name());return toDto(categoryRepo.save(c));
    }
    @Transactional
    public void delete(Long id) {
        Category c=categoryRepo.findById(id).orElseThrow(()->new EntityNotFoundException("Catégorie introuvable : "+id));
        categoryRepo.delete(c);
    }
    private CategoryDto toDto(Category c) { return new CategoryDto(c.getId(), c.getName()); }
}
