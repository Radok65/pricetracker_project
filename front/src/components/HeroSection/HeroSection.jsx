import React, { useState, useEffect } from "react";
import axios from "axios";
import styles from "./HeroSection.module.css";
import StatCard from "./StatCard";
import s25uImage from "../../Assets/images/s25uImage.webp";
import electronicIcon from "../../Assets/icons/electronics.png";

const HeroSection = () => {
  const stats = [
    { value: "100%", label: "Удобства" },
    { value: "Только", label: "Проверенные источники" },
    { value: "Всегда", label: "Рядом" },
  ];

  const featuredProductId = "680cb889d17fee1c2a22adba"; 
  const [currentPrice, setCurrentPrice] = useState(null); 

  useEffect(() => {
    const fetchProductData = async () => {
      try {
        const response = await axios.get(`http://localhost:5000/api/products/${featuredProductId}`);
        const productData = response.data;
        if (productData.priceHistory && productData.priceHistory.length > 0) {
          const latestPrice = productData.priceHistory[productData.priceHistory.length - 1].price;
          setCurrentPrice(latestPrice);
        } else {
          setCurrentPrice(productData.currentPrice || "Цена недоступна");
        }
      } catch (error) {
        console.error("Ошибка при загрузке данных о товаре:", error);
      }
    };

    fetchProductData();
  }, [featuredProductId]);

  return (
    <section className={styles.heroSection}>
      <div className={styles.heroSectionFrame}>
        <div className={styles.heroTextButtons}>
          <header className={styles.headlineSubhead}>
            <h1 className={styles.headline}>
              Отслеживай и оценивай товары в различных категориях
            </h1>
            <p className={styles.subhead}>
              PriceTracker — это веб-приложение, которое помогает вам отслеживать цены на товары.
              Получайте актуальные данные о ценах и находите лучшие предложения, чтобы сэкономить на покупках.
            </p>
          </header>
          <div className={styles.additionalInfo}>
            {stats.map((stat, index) => (
              <StatCard key={index} value={stat.value} label={stat.label} />
            ))}
          </div>
        </div>
        <article className={styles.highlightedNft}>
          <img
            src={s25uImage}
            alt="S25 Ultra"
            className={styles.nftImage}
          />
          <div className={styles.nftInfo}>
            <h2 className={styles.nftTitle}>Galaxy S25 Ultra 12/512</h2>
            <div className={styles.artistCard}>
              <div className={styles.avatarWrapper}>
                <img
                  src={electronicIcon}
                  alt="Категория Электроника"
                  className={styles.avatarImage}
                />
              </div>
              <span className={styles.artistName}>Электроника</span>
              <span className={styles.artistPrice}>
                Цена сейчас: {currentPrice !== null ? `${currentPrice} BYN` : "Загрузка..."}
              </span>
            </div>
          </div>
        </article>
      </div>
    </section>
  );
};

export default HeroSection;
