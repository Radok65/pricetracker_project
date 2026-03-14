package dev.pavel.kursovaya.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PriceHistoryRequestDTO {
    private BigDecimal price;
    private Date date;
}
