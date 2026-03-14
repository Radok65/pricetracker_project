package dev.pavel.kursovaya.repository;

import dev.pavel.kursovaya.entity.Product;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    private Product productWithSource;
    private Product productWithoutSource;
    private String existingSourceUrl = "http://example.com/product1";

    @BeforeEach
    void setUp() {
        mongoTemplate.dropCollection(Product.class);

        productWithSource = new Product();
        productWithSource.setName("Product With URL");
        productWithSource.addSource("testStore", existingSourceUrl);

        productWithoutSource = new Product();
        productWithoutSource.setName("Product Without URL");

        productRepository.saveAll(List.of(productWithSource, productWithoutSource));
    }

    @AfterEach
    void tearDown() {
        mongoTemplate.dropCollection(Product.class);
    }

    @Test
    @DisplayName("Поиск по существующему URL источника")
    void findBySourceUrl_whenUrlExistsInSources_shouldReturnProduct() {
        Optional<Product> found = productRepository.findBySourceUrl(existingSourceUrl);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(productWithSource.getName());
        assertThat(found.get().getSources()).hasSize(1);
        assertThat(found.get().getSources().get(0).getUrl()).isEqualTo(existingSourceUrl);
    }

    @Test
    @DisplayName("Поиск по несуществующему URL источника")
    void findBySourceUrl_whenUrlDoesNotExist_shouldReturnEmpty() {
        Optional<Product> found = productRepository.findBySourceUrl("http://example.com/other_url");

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Поиск всех продуктов с источниками")
    void findAllWithSources_shouldReturnOnlyProductsWithSources() {
        List<Product> found = productRepository.findAllWithSources();

        assertThat(found)
                .isNotNull()
                .hasSize(1)
                .extracting(Product::getName)
                .containsExactly("Product With URL");
    }
}