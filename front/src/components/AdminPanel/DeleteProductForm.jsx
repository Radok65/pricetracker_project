import React, { useState, useEffect } from 'react';
import axios from 'axios';
import styles from './DeleteProductForm.module.css';

const DeleteProductForm = ({ onProductDeleted }) => {
  const [products, setProducts] = useState([]);
  const [selectedProductId, setSelectedProductId] = useState('');

  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const token = localStorage.getItem('token');
        if (!token) {
          console.error('Токен отсутствует в localStorage');
          return;
        }

        const response = await axios.get('http://localhost:5000/api/products', {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });
        setProducts(response.data);
      } catch (error) {
        console.error('Ошибка при загрузке продуктов:', error);
      }
    };

    fetchProducts();
  }, []);

  const handleProductChange = (event) => {
    setSelectedProductId(event.target.value);
  };

  const handleDelete = async (event) => {
    event.preventDefault();
    if (!selectedProductId) return alert('Выберите продукт для удаления');
  
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        console.error('Токен отсутствует в localStorage');
        return;
      }
  
      await axios.delete(`http://localhost:5000/api/products/${selectedProductId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
  
      alert('Продукт успешно удален');
      setSelectedProductId('');
  
      if (onProductDeleted) {
        onProductDeleted(); 
      }
    } catch (error) {
      console.error('Ошибка при удалении продукта:', error);
      alert('Ошибка при удалении продукта. Проверьте логи для подробностей.');
    }
  };
  

  return (
    <form className={styles.formContainer} onSubmit={handleDelete}>
      <div className={styles.formGroup}>
        <label>Выберите продукт для удаления:</label>
        <select
          className={styles.inputField}
          value={selectedProductId}
          onChange={handleProductChange}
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
      <button type="submit" className={styles.deleteButton}>
        Удалить продукт
      </button>
    </form>
  );
};

export default DeleteProductForm;
