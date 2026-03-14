package dev.pavel.kursovaya.service;

import dev.pavel.kursovaya.dto.CategoryWithProductsDTO;
import dev.pavel.kursovaya.entity.Product;
import dev.pavel.kursovaya.repository.ProductRepository;
import dev.pavel.kursovaya.entity.Category;
import dev.pavel.kursovaya.repository.CategoryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    public Optional<Category> getCategoryById(ObjectId id) {
        return categoryRepository.findById(id);
    }
    public Category createCategory(Category category) {
        category.setId(null);
        return categoryRepository.save(category);
    }
    public Optional<Category> updateCategory(ObjectId id, Category categoryDetails) {
        Optional<Category> optionalCategory = categoryRepository.findById(id);
        if (optionalCategory.isPresent()) {
            Category existingCategory = optionalCategory.get();
            existingCategory.setName(categoryDetails.getName());
            existingCategory.setDescription(categoryDetails.getDescription());
            return Optional.of(categoryRepository.save(existingCategory));
        } else {
            return Optional.empty();
        }
    }
    public boolean deleteCategory(ObjectId id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }
    public List<CategoryWithProductsDTO> getCategoriesWithProducts() {
        List<Category> categories = categoryRepository.findAll();

        List<Product> allProducts = productRepository.findAll();

        Map<ObjectId, List<Product>> productsByCategoryId = allProducts.stream()
                .filter(product -> product.getCategoryId() != null)
                .collect(Collectors.groupingBy(Product::getCategoryId));

        return categories.stream()
                .map(category -> new CategoryWithProductsDTO(
                        category.getId(),
                        category.getName(),
                        category.getDescription(),
                        productsByCategoryId.getOrDefault(category.getId(), Collections.emptyList())
                ))
                .collect(Collectors.toList());
    }
}