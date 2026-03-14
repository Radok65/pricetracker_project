package dev.pavel.kursovaya.service;

import dev.pavel.kursovaya.entity.Product;
import dev.pavel.kursovaya.repository.ProductRepository;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    public List<Product> allProducts(){
        logger.debug("Fetching all products");
        return productRepository.findAll();
    }

    public Optional<Product> singleProduct(ObjectId id){
        logger.debug("Fetching product by id: {}", id);
        return productRepository.findById(id);
    }

    public List<Product> productsByCategory(ObjectId categoryId) {
        logger.debug("Fetching products by category id: {}", categoryId);
        return productRepository.findByCategoryId(categoryId);
    }

    public Product saveProduct(Product product) {
        logger.debug("Saving product (id: {})", product.getId() != null ? product.getId() : "new");
        return productRepository.save(product);
    }

    public void deleteProduct(ObjectId id) {
        logger.debug("Deleting product by id: {}", id);
        if (!productRepository.existsById(id)) {
            logger.warn("Product with id {} not found for deletion.", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Продукт не найден, чтобы его удалить");
        }
        productRepository.deleteById(id);
        logger.info("Product with id {} deleted successfully.", id);
    }
    public Optional<Product> findBySourceUrl(String sourceUrl) {
        logger.debug("Fetching product by sourceUrl: {}", sourceUrl);
        return productRepository.findBySourceUrl(sourceUrl);
    }

    public List<Product> findAllProductsToUpdate() {
        logger.debug("Fetching all products with defined sources for update task");
        return productRepository.findAllWithSources();
    }
    // -------------------------------------------------
}