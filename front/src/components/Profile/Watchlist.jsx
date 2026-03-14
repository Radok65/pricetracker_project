import React, { useState, useEffect } from 'react';
import axios from 'axios';
import ProductCard from '../../components/Marketplace/Product/ProductCard';
import styles from './Watchlist.module.css';

const Watchlist = ({ isAuthenticated, watchlist, setWatchlist }) => {
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isAuthenticated) {
      setWatchlist([]); 
      setError('Пожалуйста, войдите в аккаунт.');
      return;
    }

    const fetchWatchlist = async () => {
      try {
        const userId = localStorage.getItem('userId');
        const token = localStorage.getItem('token');

        if (!userId || !token) {
          setError('Пожалуйста, войдите в аккаунт.');
          return;
        }

        const response = await axios.get(
          `http://localhost:5000/api/auth/users/${userId}/watchlist`,
          { headers: { Authorization: `Bearer ${token}` } }
        );

        setWatchlist(response.data);
      } catch (error) {
        setError('Не удалось загрузить отслеживаемое.');
      }
    };

    fetchWatchlist();
  }, [isAuthenticated, setWatchlist]);

  if (!isAuthenticated) {
    return <p className={styles.error}>Пожалуйста, войдите в аккаунт.</p>;
  }

  if (error) return <p className={styles.error}>{error}</p>;
  if (watchlist.length === 0) return <p className={styles.empty}>Список отслеживаемого пуст</p>;

  return (
    <div className={styles.watchlist}>
      <h2 className={styles.track}>Отслеживаемые товары</h2>
      <div className={styles.productsGrid}>
        {watchlist.map((product) => (
          <div key={product._id} className={styles.productContainer}>
            <ProductCard product={product} />
            <button
              className={styles.removeButton}
              onClick={() => {
                const removeFromWatchlist = async () => {
                  const userId = localStorage.getItem('userId');
                  const token = localStorage.getItem('token');

                  try {
                    await axios.delete(
                      `http://localhost:5000/api/auth/users/${userId}/watchlist/${product.id}`,
                      { headers: { Authorization: `Bearer ${token}` } }
                    );

                    setWatchlist(watchlist.filter((item) => item.id !== product.id));
                  } catch (error) {
                    setError('Не удалось удалить товар из отслеживаемого.');
                  }
                };

                removeFromWatchlist();
              }}
            >
              Удалить из отслеживаемого
            </button>
          </div>
        ))}
      </div>
    </div>
  );
};

export default Watchlist;
