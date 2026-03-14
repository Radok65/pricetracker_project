package dev.pavel.kursovaya.controller;

// Lombok
// MongoDB / BSON
import dev.pavel.kursovaya.service.ProductService;
import dev.pavel.kursovaya.dto.PriceHistoryRequestDTO;
import dev.pavel.kursovaya.entity.Product;
import dev.pavel.kursovaya.service.FileStorageService;
import org.bson.types.ObjectId;
// SLF4j Logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// Spring Framework & Spring Boot
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
// Java Standard Library
import java.math.BigDecimal;
import java.util.ArrayList; // Импорт для инициализации списков
import java.util.Date;
import java.util.List;
import java.util.Optional;
        import java.util.HashMap; // Импорт HashMap (для инициализации)
// Локальные сервисы


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    // --- Идентификаторы магазинов (должны совпадать с ключами на фронтенде и в логике парсера) ---
    private static final String STORE_ID_ONLINER = "onliner";
    private static final String STORE_ID_21VEK = "21vek";
    private static final String STORE_ID_5ELEMENT = "5element";
    private static final String STORE_ID_ELECTROSILA = "electrosila";
    private static final String STORE_ID_AMDBY = "amdby";
    private static final String STORE_ID_NEWTOWN = "newtown";
    // ---

    @Autowired
    private ProductService productService;

    @Autowired
    private FileStorageService fileStorageService;

    // === ПУБЛИЧНЫЕ ЭНДПОИНТЫ (GET) ===

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        logger.info("Request received for getAllProducts");
        List<Product> products = productService.allProducts();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getSingleProduct(@PathVariable ObjectId id) {
        logger.info("Request received for getSingleProduct with id: {}", id);
        Optional<Product> productOpt = productService.singleProduct(id);
        return productOpt
                .map(product -> {
                    logger.info("Product found for id: {}", id);
                    return new ResponseEntity<>(product, HttpStatus.OK);
                })
                .orElseGet(() -> {
                    logger.warn("Product not found for id: {}", id);
                    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
                });
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable ObjectId categoryId) {
        logger.info("Request received for getProductsByCategory with categoryId: {}", categoryId);
        List<Product> products = productService.productsByCategory(categoryId);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // === АДМИНСКИЕ ЭНДПОИНТЫ ===

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addProduct(
            // Основные данные
            @RequestParam("name") String name,
            @RequestParam("categoryId") String categoryId,
            @RequestParam("currentPrice") BigDecimal currentPrice, // Начальная цена (может быть потом перезаписана парсером как лучшая)
            @RequestParam("description") String description,
            @RequestParam("image") MultipartFile imageFile,
            // URL Источников (необязательные - required = false)
            // Имена параметров должны совпадать с именами полей в FormData на фронтенде
            @RequestParam(name = "sourceUrl_" + STORE_ID_ONLINER, required = false) String sourceUrlOnliner,
            @RequestParam(name = "sourceUrl_" + STORE_ID_21VEK, required = false) String sourceUrl21vek,
            @RequestParam(name = "sourceUrl_" + STORE_ID_5ELEMENT, required = false) String sourceUrl5element,
            @RequestParam(name = "sourceUrl_" + STORE_ID_ELECTROSILA, required = false) String sourceUrlElectrosila,
            @RequestParam(name = "sourceUrl_" + STORE_ID_AMDBY, required = false) String sourceUrlAmdBy,
            @RequestParam(name = "sourceUrl_" + STORE_ID_NEWTOWN, required = false) String sourceUrlNewtown
    ) {

        logger.info("Attempting to add product. Name: {}", name);

        // --- Валидация ---
        if (imageFile == null || imageFile.isEmpty()) { return ResponseEntity.badRequest().body("Image file is required"); }
        if (categoryId == null || categoryId.trim().isEmpty()) { return ResponseEntity.badRequest().body("Category ID is required"); }
        if (currentPrice == null || currentPrice.compareTo(BigDecimal.ZERO) < 0) { return ResponseEntity.badRequest().body("Price must be a non-negative value."); }
        // Проверка, что хотя бы один URL указан (можно убрать, если URL необязательны)
        boolean hasAtLeastOneUrl = Optional.ofNullable(sourceUrlOnliner).map(s -> !s.isBlank()).orElse(false) ||
                Optional.ofNullable(sourceUrl21vek).map(s -> !s.isBlank()).orElse(false) ||
                Optional.ofNullable(sourceUrl5element).map(s -> !s.isBlank()).orElse(false) ||
                Optional.ofNullable(sourceUrlElectrosila).map(s -> !s.isBlank()).orElse(false) ||
                Optional.ofNullable(sourceUrlAmdBy).map(s -> !s.isBlank()).orElse(false) ||
                Optional.ofNullable(sourceUrlNewtown).map(s -> !s.isBlank()).orElse(false);
        // if (!hasAtLeastOneUrl) { return ResponseEntity.badRequest().body("At least one Source URL is required"); }
        // --- Конец Валидации ---

        try {
            ObjectId parsedCategoryId = new ObjectId(categoryId);
            String imagePath = fileStorageService.storeFile(imageFile);

            Product newProduct = new Product(); // Используем конструктор по умолчанию (@NoArgsConstructor)
            newProduct.setName(name.trim());
            newProduct.setCategoryId(parsedCategoryId);
            newProduct.setCurrentPrice(currentPrice); // Начальная цена
            newProduct.setBestPriceSource("manual_admin"); // Укажем, что цена задана админом
            newProduct.setDescription(description.trim());
            newProduct.setImage(imagePath);
            // Инициализация списков/мап (убедитесь, что @NoArgsConstructor или @Builder.Default их создает)
            if (newProduct.getSources() == null) newProduct.setSources(new ArrayList<>());
            if (newProduct.getPriceHistoryBySource() == null) newProduct.setPriceHistoryBySource(new HashMap<>());
            if (newProduct.getReviewIds() == null) newProduct.setReviewIds(new ArrayList<>());

            // Добавляем URL источников, если они переданы
            if (sourceUrlOnliner != null && !sourceUrlOnliner.isBlank()) newProduct.addSource(STORE_ID_ONLINER, sourceUrlOnliner.trim());
            if (sourceUrl21vek != null && !sourceUrl21vek.isBlank()) newProduct.addSource(STORE_ID_21VEK, sourceUrl21vek.trim());
            if (sourceUrl5element != null && !sourceUrl5element.isBlank()) newProduct.addSource(STORE_ID_5ELEMENT, sourceUrl5element.trim());
            if (sourceUrlElectrosila != null && !sourceUrlElectrosila.isBlank()) newProduct.addSource(STORE_ID_ELECTROSILA, sourceUrlElectrosila.trim());
            if (sourceUrlAmdBy != null && !sourceUrlAmdBy.isBlank()) newProduct.addSource(STORE_ID_AMDBY, sourceUrlAmdBy.trim());
            if (sourceUrlNewtown != null && !sourceUrlNewtown.isBlank()) newProduct.addSource(STORE_ID_NEWTOWN, sourceUrlNewtown.trim());

            newProduct.setAverageRating(null);

            Product savedProduct = productService.saveProduct(newProduct);
            logger.info("Product added successfully with ID: {}", savedProduct.getId());
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {
            logger.warn("Add product failed: Invalid Category ID format. Input='{}', Error: {}", categoryId, e.getMessage());
            return ResponseEntity.badRequest().body("Invalid Category ID format: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Could not add product due to unexpected error.", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Could not add product: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProduct(
            @PathVariable ObjectId id,
            // Основные данные
            @RequestParam("name") String name,
            @RequestParam("currentPrice") BigDecimal currentPrice, // Подумайте, нужно ли админу менять currentPrice напрямую
            @RequestParam("description") String description,
            // URL Источников (опциональные)
            @RequestParam(name = "sourceUrl_" + STORE_ID_ONLINER, required = false) String sourceUrlOnliner,
            @RequestParam(name = "sourceUrl_" + STORE_ID_21VEK, required = false) String sourceUrl21vek,
            @RequestParam(name = "sourceUrl_" + STORE_ID_5ELEMENT, required = false) String sourceUrl5element,
            @RequestParam(name = "sourceUrl_" + STORE_ID_ELECTROSILA, required = false) String sourceUrlElectrosila,
            @RequestParam(name = "sourceUrl_" + STORE_ID_AMDBY, required = false) String sourceUrlAmdBy,
            @RequestParam(name = "sourceUrl_" + STORE_ID_NEWTOWN, required = false) String sourceUrlNewtown,
            // Изображение (опционально)
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) {

        logger.info("Attempting to update product with ID: {}", id);
        // --- Валидация ---
        if (currentPrice == null || currentPrice.compareTo(BigDecimal.ZERO) < 0) { return ResponseEntity.badRequest().body("Price must be a non-negative value."); }
        // Можно добавить проверку на хотя бы один URL, если это нужно
        // --- Конец Валидации ---

        try {
            Product existingProduct = productService.singleProduct(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

            // Обновляем основные поля
            existingProduct.setName(name.trim());
            existingProduct.setDescription(description.trim());

            // Обновление цены админом - С ОСТОРОЖНОСТЬЮ!
            // Это перезапишет лучшую цену, найденную парсером.
            // Возможно, стоит убрать это поле из формы редактирования для админа?
            // Или добавить отдельный механизм ручной коррекции.
            if (existingProduct.getCurrentPrice() == null || existingProduct.getCurrentPrice().compareTo(currentPrice) != 0) {
                logger.warn("Admin manually updating price for product {} from {} to {}. This overrides scraped best price.", id, existingProduct.getCurrentPrice(), currentPrice);
                existingProduct.setCurrentPrice(currentPrice);
                existingProduct.setBestPriceSource("manual_admin_" + new Date().getTime()); // Помечаем ручное обновление
                // Добавлять ли в историю? Для какого магазина? Пропускаем добавление в историю здесь.
            }

            // Обновляем изображение (если передано)
            if (imageFile != null && !imageFile.isEmpty()) {
                if (existingProduct.getImage() != null) {
                    fileStorageService.deleteFile(existingProduct.getImage());
                }
                String newImagePath = fileStorageService.storeFile(imageFile);
                existingProduct.setImage(newImagePath);
                logger.info("Image updated for product {}. New path: {}", id, newImagePath);
            }

            // Обновляем список источников (полностью заменяем старый список новыми данными)
            logger.debug("Updating sources for product {}", id);
            if (existingProduct.getSources() == null) existingProduct.setSources(new ArrayList<>());
            existingProduct.getSources().clear(); // Очищаем старые
            if (sourceUrlOnliner != null && !sourceUrlOnliner.isBlank()) existingProduct.addSource(STORE_ID_ONLINER, sourceUrlOnliner.trim());
            if (sourceUrl21vek != null && !sourceUrl21vek.isBlank()) existingProduct.addSource(STORE_ID_21VEK, sourceUrl21vek.trim());
            if (sourceUrl5element != null && !sourceUrl5element.isBlank()) existingProduct.addSource(STORE_ID_5ELEMENT, sourceUrl5element.trim());
            if (sourceUrlElectrosila != null && !sourceUrlElectrosila.isBlank()) existingProduct.addSource(STORE_ID_ELECTROSILA, sourceUrlElectrosila.trim());
            if (sourceUrlAmdBy != null && !sourceUrlAmdBy.isBlank()) existingProduct.addSource(STORE_ID_AMDBY, sourceUrlAmdBy.trim());
            if (sourceUrlNewtown != null && !sourceUrlNewtown.isBlank()) existingProduct.addSource(STORE_ID_NEWTOWN, sourceUrlNewtown.trim());

            Product updatedProduct = productService.saveProduct(existingProduct);
            logger.info("Product {} updated successfully.", id);
            return ResponseEntity.ok(updatedProduct);

        } catch (ResponseStatusException e) { return ResponseEntity.status(e.getStatusCode()).body(e.getReason()); }
        catch (IllegalArgumentException e) { /* Ошибка ObjectId при парсинге ID категории, если бы она тут была */ return ResponseEntity.badRequest().body("Invalid format for update: " + e.getMessage());}
        catch (Exception e) { logger.error("Could not update product {}: {}", id, e.getMessage(), e); return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not update product: " + e.getMessage());}
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable ObjectId id) {
        // ... (Логика удаления остается прежней, использует FileStorageService и ProductService) ...
        logger.info("Attempting to delete product with ID: {}", id);
        try {
            Product productToDelete = productService.singleProduct(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            if (productToDelete.getImage() != null) {
                logger.info("Deleting image file: {}", productToDelete.getImage());
                fileStorageService.deleteFile(productToDelete.getImage());
            }
            productService.deleteProduct(id);
            logger.info("Product {} deleted successfully.", id);
            return ResponseEntity.noContent().build();
        } catch (ResponseStatusException e) { return ResponseEntity.status(e.getStatusCode()).body(e.getReason()); }
        catch (Exception e) { logger.error("Could not delete product {}: {}", id, e.getMessage(), e); return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not delete product: " + e.getMessage()); }
    }

    // Этот эндпоинт для ручного добавления истории цен, вероятно, больше не нужен,
    // так как цены добавляет парсер автоматически для каждого источника.
    // Если решите оставить, его нужно будет адаптировать под новую структуру priceHistoryBySource.
    @PostMapping("/{productId}/priceHistory")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addPriceHistoryEntry(@PathVariable ObjectId productId, @RequestBody PriceHistoryRequestDTO request) {
        logger.warn("Manual addition to price history is likely deprecated due to multi-source parsing. Request for product {}", productId);
        // TODO: Адаптировать или удалить этот метод
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body("Manual price history addition needs rework for multi-source structure.");
        /* Старая логика:
        if (request.getPrice() == null || request.getDate() == null) { //... }
        try { Product product = productService.singleProduct(productId)...; product.addPriceHistory("manual_admin", request.getDate(), request.getPrice()); ... } catch ...
        */
    }
}

