import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import styles from './ProductCard.module.css';
import axios from 'axios';

const baseImageUrl = 'http://localhost:5000';

const ProductCard = ({ product }) => {
  const [currentPrice, setCurrentPrice] = useState(product.currentPrice);
  const [averageRating, setAverageRating] = useState(null); 

  useEffect(() => {
      const fetchProductData = async () => {
      try {
        const response = await axios.get(`http://localhost:5000/api/products/${product.id}`);
        const productData = response.data;
        if (productData.priceHistory && productData.priceHistory.length > 0) {
          const latestPrice = productData.priceHistory[productData.priceHistory.length - 1].price;
          setCurrentPrice(latestPrice);
        }
        if (productData.averageRating !== undefined) {
          setAverageRating(productData.averageRating);
        }
      } catch (error) {
        console.error('Ошибка при загрузке данных продукта:', error);
      }
    };

    fetchProductData();
  }, [product.id]);

  return (
    <Link to={`/product/${product.id}`} className={styles.nostyle}>
      <div className={styles.productCard}>
        <img
          src={`${baseImageUrl}${product.image}`}
          alt={product.name}
          className={styles.productImage}
        />
        <h3 className={styles.productName}>{product.name}</h3>
        <p className={styles.productDescription}>{product.description}</p>
        <div className={styles.productPrices}>
          <span className={styles.productCurrentPrice}>
            {currentPrice !== null ? `${currentPrice} BYN ` : 'Загрузка...'}
          </span>
        </div>
        <div className={styles.productRating}>
          {averageRating !== null
            ? `Средняя оценка: ${averageRating.toFixed(1)} ★`
            : 'Оценок пока нет'}
        </div>
      </div>
    </Link>
  );
};

export default ProductCard;
