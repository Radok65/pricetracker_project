package dev.pavel.kursovaya.repository;

import java.math.BigDecimal;

public interface WebsiteScraper {

    BigDecimal scrapePrice(String url);

    String getStoreId();

    void shutdown();

}