import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import AddProductForm from '../components/AdminPanel/AddProductForm';
import DeleteProductForm from '../components/AdminPanel/DeleteProductForm';
import EditProductForm from '../components/AdminPanel/EditProductForm';

import axios from 'axios';
import styles from './AdminPanel.module.css';

const AdminPanel = () => {
  const [products, setProducts] = useState([]);

  const fetchProducts = async () => {
    try {
      const response = await axios.get('http://localhost:5000/api/products');
      setProducts(response.data);
    } catch (error) {
      console.error('Ошибка при загрузке продуктов:', error);
    }
  };

  useEffect(() => {
    fetchProducts();
  }, []);

  return (
    <div className={styles.panelContainer}>
      <header className={styles.panelHeader}>
        <h1>Панель администратора</h1>
        <Link to="/profile" className={styles.backButton}>
          Вернуться в личный кабинет
        </Link>
      </header>
      <div className={styles.section}>
        <h2>Добавление продукта</h2>
        <AddProductForm onProductAdded={fetchProducts} />
      </div>
      <div className={styles.section}>
        <h2>Удаление продукта</h2>
        <DeleteProductForm onProductDeleted={fetchProducts} products={products} />
      </div>
      <div className={styles.section}>
        <h2>Редактирование продукта</h2>
        <EditProductForm onProductUpdated={fetchProducts} products={products} />
      </div>
    </div>
  );
};

export default AdminPanel;
