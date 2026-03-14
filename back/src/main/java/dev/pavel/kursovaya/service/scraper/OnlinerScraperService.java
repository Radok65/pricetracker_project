package dev.pavel.kursovaya.service.scraper;

import dev.pavel.kursovaya.repository.WebsiteScraper;
import io.github.bonigarcia.wdm.WebDriverManager;
import jakarta.annotation.PreDestroy;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Service
public class OnlinerScraperService implements WebsiteScraper {

    private static final Logger logger = LoggerFactory.getLogger(OnlinerScraperService.class);
    private static final String STORE_ID = "onliner";
    private WebDriver driver;

    private static final List<String> PRICE_SELECTORS = Arrays.asList(
            "#container > div > div > div > div > div.catalog-content.js-scrolling-area > div.product.product_adverts.b-offers.js-product > main > div > div > div.offers-description > div.offers-description__info > div.offers-description__details > div.offers-description__price-group > div.offers-description__price.offers-description__price_secondary",
            "#container > div > div > div > div > div.old > div.catalog-content > div.product.product_details.b-offers > main > div > div > div.offers-description > div.offers-description__info > div.offers-description__details > div.offers-description__price-group > div > a",
            "#container > div > div > div > div > div.catalog-content > div.product.product_details.b-offers > main > div > div > div.offers-description > div.offers-description__info > div.offers-description__details > div.offers-description__price-group > div > a"
    );

    public OnlinerScraperService() {
        initializeDriver();
    }

    private void initializeDriver() {
        try {
            logger.info("[{}] Initializing WebDriver...", STORE_ID);
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--remote-allow-origins=*");
            this.driver = new ChromeDriver(options);
            logger.info("[{}] WebDriver initialized.", STORE_ID);
        } catch (Exception e) {
            logger.error("[{}] Failed to initialize WebDriver", STORE_ID, e);
            this.driver = null;
        }
    }

    @Override
    public String getStoreId() {
        return STORE_ID;
    }

    @Override
    public BigDecimal scrapePrice(String productUrl) {
        if (this.driver == null) {
            logger.error("[{}] WebDriver is not initialized. Cannot scrape price from URL: {}", STORE_ID, productUrl);
            return null;
        }
        logger.info("[{}] Attempting to scrape price from URL: {}", STORE_ID, productUrl);
        try {
            driver.get(productUrl);
            WebElement priceElement = null;

            for (String selector : PRICE_SELECTORS) {
                logger.debug("[{}] Trying selector: {}", STORE_ID, selector);
                try {
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
                    priceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(selector)));
                    if (priceElement != null) {
                        logger.info("[{}] Found visible price element using selector: {}", STORE_ID, selector);
                        break;
                    }
                } catch (TimeoutException te) {
                    logger.debug("[{}] Selector '{}' timed out or element not visible yet.", STORE_ID, selector);
                } catch (Exception e) {
                    logger.warn("[{}] Error trying selector '{}': {}", STORE_ID, selector, e.getMessage());
                }
            }

            if (priceElement == null) {
                logger.error("[{}] Could not find visible price element using any provided selectors for URL: {}", STORE_ID, productUrl);
                return null;
            }

            String rawPriceText = priceElement.getText();
            logger.info("[{}] URL: {}, Raw price text: {}", STORE_ID, productUrl, rawPriceText);

            String priceToParse = rawPriceText.toLowerCase();
            priceToParse = priceToParse.replace("от", "").trim();
            int currencyPos = priceToParse.indexOf("р");
            if (currencyPos != -1) {
                priceToParse = priceToParse.substring(0, currencyPos).trim();
            }
            priceToParse = priceToParse.replaceAll("[^\\d,.]*$", "").trim();
            priceToParse = priceToParse.replaceAll("\\s+", "");
            String cleanedPriceText = priceToParse.replace(",", ".");

            logger.debug("[{}] URL: {}, Cleaned price text for BigDecimal: {}", STORE_ID, productUrl, cleanedPriceText);

            if (!cleanedPriceText.isEmpty()) {
                if (cleanedPriceText.indexOf('.') != cleanedPriceText.lastIndexOf('.')) {
                    logger.error("[{}] URL: {}, Multiple decimal points found after cleaning: '{}'", STORE_ID, productUrl, cleanedPriceText);
                    return null;
                }
                BigDecimal currentPrice = new BigDecimal(cleanedPriceText);
                logger.info("[{}] URL: {}, Parsed price: {}", STORE_ID, productUrl, currentPrice);
                return currentPrice;
            } else {
                logger.warn("[{}] Could not extract numeric price from '{}' for URL: {}", STORE_ID, rawPriceText, productUrl);
                return null;
            }

        } catch (Exception e) {
            logger.error("[{}] General error scraping price for URL {}: {}", STORE_ID, productUrl, e.getMessage(), e);
            if (e.getMessage() != null && (e.getMessage().contains("driver has died") || e.getMessage().contains("invalid session id"))) {
                logger.error("[{}] WebDriver seems to have died. Reinitializing...", STORE_ID);
                shutdown();
                initializeDriver();
            }
        }
        return null;
    }

    @Override
    @PreDestroy
    public void shutdown() {
        if (this.driver != null) {
            logger.info("[{}] Shutting down WebDriver...", STORE_ID);
            try { this.driver.quit(); }
            catch (Exception e) { logger.error("[{}] Error shutting down WebDriver", STORE_ID, e); }
            finally { this.driver = null; }
        }
    }
}