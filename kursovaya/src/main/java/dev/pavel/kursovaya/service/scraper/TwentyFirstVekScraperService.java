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
public class TwentyFirstVekScraperService implements WebsiteScraper {

    private static final Logger logger = LoggerFactory.getLogger(TwentyFirstVekScraperService.class);
    private static final String STORE_ID = "21vek";
    private WebDriver driver;

    private static final List<String> PRICE_SELECTORS = Arrays.asList(
            "#content > div > div.ProductCardBasicTab_wrapper__fEA_b > div.ProductCardBasicTab_topBlock__Zuh_S > div.StaticBlock_container__4fYJ3 > div > div.StaticBlock_wrapper__fPqRe > div.StaticBlock_inlineIndent__X4BxI > div.BonusHint_container__D0MBI > div.Prices_wrapper__udFXL > div.Prices_priceContainer__Kq0OQ > span"
    );

    public TwentyFirstVekScraperService() {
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
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/110.0.0.0 Safari/537.36");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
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
                    List<WebElement> elements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector(selector)));
                    if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                        priceElement = elements.get(0);
                        logger.info("[{}] Found price element using selector: {}", STORE_ID, selector);
                        break;
                    }
                } catch (TimeoutException te) {
                    logger.debug("[{}] Selector '{}' timed out.", STORE_ID, selector);
                } catch (Exception e) {
                    logger.warn("[{}] Error trying selector '{}': {}", STORE_ID, selector, e.getMessage());
                }
            }

            if (priceElement == null) {
                logger.warn("[{}] Price element not found for URL: {}", STORE_ID, productUrl);
                return null;
            }

            String rawPriceText = priceElement.getText();
            logger.info("[{}] URL: {}, Raw price text: {}", STORE_ID, productUrl, rawPriceText);

            String cleanedPriceText = rawPriceText
                    .replaceAll("[^\\d,]", "")
                    .replace(",", ".")
                    .trim();

            logger.debug("[{}] URL: {}, Cleaned price text: {}", STORE_ID, productUrl, cleanedPriceText);

            if (!cleanedPriceText.isEmpty()) {
                if (cleanedPriceText.indexOf('.') != cleanedPriceText.lastIndexOf('.')) {
                    logger.error("[{}] Multiple decimal points found after cleaning: '{}'", STORE_ID, cleanedPriceText);
                    return null;
                }
                try {
                    BigDecimal price = new BigDecimal(cleanedPriceText);
                    logger.info("[{}] URL: {}, Parsed price: {}", STORE_ID, productUrl, price);
                    return price;
                } catch (NumberFormatException nfe) {
                    logger.error("[{}] Failed to parse '{}' to BigDecimal for URL: {}", STORE_ID, cleanedPriceText, productUrl, nfe);
                    return null;
                }
            } else {
                logger.warn("[{}] Could not extract numeric price from '{}' for URL: {}", STORE_ID, rawPriceText, productUrl);
                return null;
            }

        } catch (Exception e) {
            logger.error("[{}] An error occurred while scraping price from URL: {}", STORE_ID, productUrl, e);
            return null;
        }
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