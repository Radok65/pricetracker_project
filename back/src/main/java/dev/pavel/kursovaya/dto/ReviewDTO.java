package dev.pavel.kursovaya.dto;

import lombok.Data;

@Data
public class ReviewDTO {
    private String comment;
    private Integer rating;
    private String productId;
}