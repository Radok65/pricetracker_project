import React, { useState, useEffect } from 'react';
import axios from 'axios';
import styles from './EditProductForm.module.css';

const EditProductForm = ({ onProductUpdated }) => {
  const [products, setProducts] = useState([]);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    currentPrice: '',
    description: '',
    image: null,
  });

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
    const productId = event.target.value;
    const product = products.find((p) => p.id === productId);
    setSelectedProduct(product);
    setFormData({
      name: product.name,
      currentPrice: product.currentPrice,
      description: product.description,
      image: null,
    });
  };

  const handleInputChange = (event) => {
    const { name, value } = event.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleFileChange = (event) => {
    setFormData({ ...formData, image: event.target.files[0] });
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!selectedProduct) return alert('Выберите продукт для редактирования');
  
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        console.error('Токен отсутствует в localStorage');
        return;
      }
  
      const data = new FormData();
      data.append('name', formData.name);
      data.append('currentPrice', formData.currentPrice);
      data.append('description', formData.description);
      if (formData.image) data.append('image', formData.image);
  
      await axios.put(`http://localhost:5000/api/products/${selectedProduct.id}`, data, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
  
      alert('Продукт успешно обновлен');
  
      if (onProductUpdated) {
        onProductUpdated(); 
      }
    } catch (error) {
      console.error('Ошибка при редактировании продукта:', error);
      alert('Ошибка при редактировании продукта. Проверьте логи для подробностей.');
    }
  };
  

  return (
    <form className={styles.formContainer} onSubmit={handleSubmit}>
      <div className={styles.formGroup}>
        <label>Выберите продукт для редактирования:</label>
        <select
          className={styles.inputField}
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
      {selectedProduct && (
        <>
          <div className={styles.formGroup}>
            <label>Название:</label>
            <input
              type="text"
              name="name"
              className={styles.inputField}
              value={formData.name}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className={styles.formGroup}>
            <label>Цена:</label>
            <input
              type="number"
              name="currentPrice"
              className={styles.inputField}
              value={formData.currentPrice}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className={styles.formGroup}>
            <label>Описание:</label>
            <textarea
              name="description"
              className={styles.inputField}
              value={formData.description}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className={styles.formGroup}>
            <label>Изображение:</label>
            <input
              type="file"
              name="image"
              className={styles.inputField}
              accept="image/*"
              onChange={handleFileChange}
            />
          </div>
          <button type="submit" className={styles.submitButton}>
            Сохранить изменения
          </button>
        </>
      )}
    </form>
  );
};

export default EditProductForm;
