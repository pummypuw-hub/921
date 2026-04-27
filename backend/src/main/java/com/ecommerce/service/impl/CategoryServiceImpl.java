package com.ecommerce.service.impl;

import com.ecommerce.entity.Category;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findByStatusOrderBySortAsc(1);
    }
    
    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findByStatusOrderBySortAsc(1);
        
        Map<Long, List<Category>> groupByParent = allCategories.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        
        return buildTree(groupByParent, 0L);
    }
    
    private List<Category> buildTree(Map<Long, List<Category>> groupByParent, Long parentId) {
        List<Category> categories = groupByParent.getOrDefault(parentId, new ArrayList<>());
        for (Category category : categories) {
            if (groupByParent.containsKey(category.getId())) {
                List<Category> children = buildTree(groupByParent, category.getId());
            }
        }
        return categories;
    }
    
    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
    }
    
    @Override
    @Transactional
    public Category createCategory(Category category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        return categoryRepository.save(category);
    }
    
    @Override
    @Transactional
    public Category updateCategory(Long id, Category category) {
        Category existCategory = getCategoryById(id);
        
        if (category.getName() != null) {
            existCategory.setName(category.getName());
        }
        if (category.getParentId() != null) {
            existCategory.setParentId(category.getParentId());
        }
        if (category.getIcon() != null) {
            existCategory.setIcon(category.getIcon());
        }
        if (category.getSort() != null) {
            existCategory.setSort(category.getSort());
        }
        if (category.getStatus() != null) {
            existCategory.setStatus(category.getStatus());
        }
        
        return categoryRepository.save(existCategory);
    }
    
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
    
    @Override
    public List<Category> getChildCategories(Long parentId) {
        return categoryRepository.findByParentIdAndStatusOrderBySortAsc(parentId, 1);
    }
}
