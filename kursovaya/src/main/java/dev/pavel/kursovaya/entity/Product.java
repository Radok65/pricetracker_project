package dev.pavel.kursovaya.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;

    private String name;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId categoryId;

    private BigDecimal currentPrice;
    private String bestPriceSource;

    private String description;
    private String image;
    private Double averageRating;

    private List<SourceInfo> sources = new ArrayList<>();

    private Map<String, List<PriceHistoryEntry>> priceHistoryBySource = new HashMap<>();

    @DocumentReference(lazy = true)

    private List<Review> reviewIds = new ArrayList<>();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SourceInfo {
        @Indexed
        private String url;
        private String storeId;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PriceHistoryEntry {
        private Date date;
        private BigDecimal price;
    }

    public void addSource(String storeId, String url) {
        if (this.sources == null) {
            this.sources = new ArrayList<>();
        }
        boolean exists = this.sources.stream().anyMatch(s -> s.getUrl() != null && s.getUrl().equalsIgnoreCase(url));
        if (!exists) {
            this.sources.add(new SourceInfo(url, storeId));
        }
    }

    public void addPriceHistory(String storeId, Date date, BigDecimal price) {
        if (this.priceHistoryBySource == null) {
            this.priceHistoryBySource = new HashMap<>();
        }
        List<PriceHistoryEntry> history = this.priceHistoryBySource.computeIfAbsent(storeId, k -> new ArrayList<>());

        history.add(new PriceHistoryEntry(date, price));
    }
}