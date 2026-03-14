package dev.pavel.kursovaya.dto;

import dev.pavel.kursovaya.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryWithProductsDTO {
    private ObjectId id;
    private String name;
    private String description;
    private List<Product> products;
}