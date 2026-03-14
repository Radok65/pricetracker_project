package dev.pavel.kursovaya.service.scraper;

import dev.pavel.kursovaya.repository.WebsiteScraper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScraperFactory {

    private final Map<String, WebsiteScraper> scrapers;

    @Autowired
    public ScraperFactory(List<WebsiteScraper> scraperList) {
        this.scrapers = scraperList.stream()
                .collect(Collectors.toMap(WebsiteScraper::getStoreId, Function.identity()));
    }

    public Optional<WebsiteScraper> getScraper(String storeId) {
        return Optional.ofNullable(scrapers.get(storeId));
    }
}