import React, { useState, useEffect } from 'react';
import axios from 'axios';
import styles from './GraphData.module.css';

const GraphData = ({ onGraphDataUpdated }) => {
  const [products, setProducts] = useState([]);
  const [selectedProductId, setSelectedProductId] = useState('');
  const [price, setPrice] = useState('');
  const [date, setDate] = useState('');
  const [lastDate, setLastDate] = useState(''); 
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');


  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const response = await axios.get('http://localhost:5000/api/products');
        setProducts(response.data);
      } catch (err) {
        console.error('Ошибка при загрузке продуктов:', err);
      }
    };

    fetchProducts();
  }, []);

  const handleProductSelect = async (e) => {
    const productId = e.target.value;
    setSelectedProductId(productId);
    setPrice('');
    setDate('');
    setLastDate('');

    if (productId) {
      try {
        const response = await axios.get(`http://localhost:5000/api/products/${productId}`);
        const product = response.data;

        if (product.priceHistory && product.priceHistory.length > 0) {
          const lastPriceEntry = product.priceHistory[product.priceHistory.length - 1];
          const lastPriceDate = new Date(lastPriceEntry.date).toISOString().split('T')[0]; // Формат YYYY-MM-DD
          setLastDate(lastPriceDate);
        } else {
          setLastDate('');
        }
      } catch (err) {
        console.error('Ошибка при загрузке данных продукта:', err);
      }
    }
  };

  const handleAddPriceData = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
  
    const token = localStorage.getItem('token');
    if (!token) {
      setError('Вы не авторизованы. Пожалуйста, войдите в систему.');
      return;
    }
  
    if (!selectedProductId || !price || !date) {
      setError('Заполните все поля.');
      return;
    }
  
    if (lastDate && new Date(date) <= new Date(lastDate)) {
      setError('Дата должна быть больше последней даты в графике.');
      return;
    }
  
    try {
      const config = {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      };
  
      await axios.post(
        `http://localhost:5000/api/products/${selectedProductId}/priceHistory`,
        {
          price: parseFloat(price),
          date: new Date(date),
        },
        config
      );
  
      setSuccess('Данные успешно добавлены.');
      setPrice('');
      setDate('');
  
      const response = await axios.get(`http://localhost:5000/api/products/${selectedProductId}`, config);
      const updatedProduct = response.data;
  
      setProducts((prevProducts) =>
        prevProducts.map((product) =>
          product.id === updatedProduct.id ? updatedProduct : product
        )
      );
  
      if (updatedProduct.priceHistory && updatedProduct.priceHistory.length > 0) {
        const lastPriceEntry =
          updatedProduct.priceHistory[updatedProduct.priceHistory.length - 1];
        const lastPriceDate = new Date(lastPriceEntry.date).toISOString().split('T')[0];
        setLastDate(lastPriceDate);
      }
  
      onGraphDataUpdated(selectedProductId);
    } catch (err) {
      console.error('Ошибка при добавлении данных:', err);
      setError(err.response?.data?.message || 'Ошибка при добавлении данных.');
    }
  };

  return (
    <div className={styles.graphDataContainer}>
      {error && <p className={styles.error}>{error}</p>}
      {success && <p className={styles.success}>{success}</p>}
      <form onSubmit={handleAddPriceData} className={styles.form}>
        <div className={styles.field}>
          <label htmlFor="product">Выберите продукт:</label>
          <select
            id="product"
            value={selectedProductId}
            onChange={handleProductSelect}
            required
          >
            <option value="">Выберите продукт</option>
            {products.map((product) => (
              <option key={product.id} value={product.id}>
                {product.name}
              </option>
            ))}
          </select>
        </div>
        <div className={styles.field}>
          <label htmlFor="price">Цена:</label>
          <input
            type="number"
            id="price"
            value={price}
            onChange={(e) => setPrice(e.target.value)}
            required
          />
        </div>
        <div className={styles.field}>
          <label htmlFor="date">Дата:</label>
          <input
            type="date"
            id="date"
            value={date}
            onChange={(e) => setDate(e.target.value)}
            min={lastDate} 
            required
          />
          {lastDate && <p className={styles.info}>Дата должна быть больше {lastDate}</p>}
        </div>
        <button type="submit" className={styles.addButton}>Добавить данные</button>
      </form>
    </div>
  );
};

export default GraphData;
