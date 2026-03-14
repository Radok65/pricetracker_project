package dev.pavel.kursovaya.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "reviews")
public class Review {
    @Id
    private ObjectId id;
    private ObjectId productId;
    private ObjectId userId;
    private String userName;
    private String comment;
    private Integer rating;
    private Date createdAt;
    public Review(String comment) {
        this.comment = comment;
        this.createdAt = new Date();
    }
}