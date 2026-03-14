package dev.pavel.kursovaya.task;

import dev.pavel.kursovaya.service.scraper.ScraperFactory;
import dev.pavel.kursovaya.entity.Product;
import dev.pavel.kursovaya.repository.WebsiteScraper;
import dev.pavel.kursovaya.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Component
public class ScheduledTasks {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTasks.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private ScraperFactory scraperFactory;

    @Scheduled(fixedRate = 14400000, initialDelay = 60000)
    public void updateAllProductPrices() {
        logger.info(">>> Starting scheduled task: updateAllProductPrices <<<");

        List<Product> productsToUpdate = productService.allProducts();
        logger.info("Found {} total products to check for updates.", productsToUpdate.size());

        int updatedProductsCount = 0;
        int totalScrapeAttempts = 0;
        int successfulScrapes = 0;
        int failedScrapes = 0;
        long taskStartTime = System.currentTimeMillis();

        for (Product product : productsToUpdate) {
            if (product.getSources() == null || product.getSources().isEmpty()) {
                logger.trace("Skipping product ID {} (name: {}): No sources defined.", product.getId(), product.getName());
                continue;
            }

            logger.info("--- Processing product ID {} (name: {}) ---", product.getId(), product.getName());
            Map<String, BigDecimal> currentRunPrices = new HashMap<>();
            boolean needsSaving = false;

            for (Product.SourceInfo sourceInfo : product.getSources()) {
                totalScrapeAttempts++;
                String storeId = sourceInfo.getStoreId();
                String url = sourceInfo.getUrl();

                if (url == null || url.isBlank()) {
                    logger.warn("Skipping empty URL for store {} in product {}", storeId, product.getId());
                    failedScrapes++;
                    continue;
                }

                Optional<WebsiteScraper> scraperOpt = scraperFactory.getScraper(storeId);

                if (scraperOpt.isPresent()) {
                    WebsiteScraper scraper = scraperOpt.get();
                    BigDecimal newPrice = null;
                    try {
                        newPrice = scraper.scrapePrice(url);

                        if (newPrice != null) {
                            successfulScrapes++;
                            logger.debug("Successfully scraped price {} for product {} from store {}", newPrice, product.getId(), storeId);
                            currentRunPrices.put(storeId, newPrice);

                            product.addPriceHistory(storeId, new Date(), newPrice);
                            needsSaving = true;
                        } else {
                            failedScrapes++;
                            logger.warn("Failed to get price for product {} from store {}", product.getId(), storeId);
                        }

                        try {
                            long delaySeconds = 5 + (long)(Math.random() * 5);
                            logger.trace("Sleeping for {} seconds after scraping {}...", delaySeconds, storeId);
                            Thread.sleep(delaySeconds * 1000);
                        } catch (InterruptedException e) { Thread.currentThread().interrupt(); logger.warn("Scraping delay interrupted."); break; }

                    } catch (Exception e) {
                        failedScrapes++;
                        logger.error("Error during scraping for product {}, store {}: {}", product.getId(), storeId, e.getMessage(), e);
                    }
                } else {
                    failedScrapes++;
                    logger.warn("No scraper found for store ID: '{}' for product {}", storeId, product.getId());
                }
                if (Thread.currentThread().isInterrupted()) break;
            }

            if (!currentRunPrices.isEmpty()) {
                BigDecimal minPrice = null;
                String minPriceSource = null;

                for (Map.Entry<String, BigDecimal> entry : currentRunPrices.entrySet()) {
                    if (minPrice == null || entry.getValue().compareTo(minPrice) < 0) {
                        minPrice = entry.getValue();
                        minPriceSource = entry.getKey();
                    }
                }

                if (minPrice != null && (product.getCurrentPrice() == null || product.getCurrentPrice().compareTo(minPrice) != 0)) {
                    logger.info("Updating BEST price for product ID {}. Old: {} (from {}), New: {} (from {})",
                            product.getId(), product.getCurrentPrice(), product.getBestPriceSource(), minPrice, minPriceSource);
                    product.setCurrentPrice(minPrice);
                    product.setBestPriceSource(minPriceSource);
                    needsSaving = true;
                }
            } else {
                logger.warn("No prices were successfully scraped for product ID {} in this run. Best price not updated.", product.getId());
            }

            if (needsSaving) {
                try {
                    productService.saveProduct(product);
                    updatedProductsCount++;
                    logger.debug("Product {} saved with updated price/history.", product.getId());
                } catch (Exception e) {
                    logger.error("Failed to save updated product {}: {}", product.getId(), e.getMessage(), e);
                }
            }

            if (Thread.currentThread().isInterrupted()) { logger.warn("Task interrupted, stopping product loop."); break; }

        }

        long taskEndTime = System.currentTimeMillis();
        logger.info(">>> Finished scheduled task: updateAllProductPrices. Duration: {} ms. Products Processed: {}, Updated in DB: {}, Total Scrapes: {}, Successful: {}, Failed: {} <<<",
                (taskEndTime - taskStartTime), productsToUpdate.size(), updatedProductsCount, totalScrapeAttempts, successfulScrapes, failedScrapes);
    }
}