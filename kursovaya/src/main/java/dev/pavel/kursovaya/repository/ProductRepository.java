package dev.pavel.kursovaya.repository;

import dev.pavel.kursovaya.entity.Product;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query; // Добавлен импорт @Query
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends MongoRepository<Product, ObjectId> {

    // Поиск продуктов по ID категории
    List<Product> findByCategoryId(ObjectId categoryId);

    // Поиск продукта по URL в списке sources.
    // Используем @Query, т.к. стандартный метод не сработает для поиска внутри списка объектов.
    // 'sources.url' - обращаемся к полю url внутри элементов списка sources.
    @Query("{ 'sources.url' : ?0 }")
    Optional<Product> findBySourceUrl(String sourceUrl);

    // Поиск всех продуктов, у которых поле sources существует, не равно null и не пустое.
    // Использует явный MongoDB @Query.
    // { $exists: true } - поле есть
    // { $ne: null } - поле не null
    // { $not: { $size: 0 } } - массив не пустой
    @Query("{ 'sources' : { $exists: true, $ne: null, $not: { $size: 0 } } }")
    List<Product> findAllWithSources(); // Переименован для ясности

    // Старый метод findBySourceUrlExists закомментирован, т.к. он вызывал ошибку
    // и новый @Query-метод findAllWithSources() лучше подходит для задачи парсера.
    // List<Product> findBySourceUrlExists(boolean exists);

}