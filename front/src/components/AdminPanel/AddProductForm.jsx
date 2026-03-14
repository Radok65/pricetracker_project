// src/components/AdminPanel/AddProductForm.jsx
import React, { useState, useEffect } from 'react';
import axios from 'axios';
import styles from './AddProductForm.module.css';

const STORES = [
    { id: 'onliner', name: 'Onliner.by' },
    { id: '21vek', name: '21vek.by' },
    { id: '5element', name: '5 Элемент' },
];

const AddProductForm = ({ onProductAdded }) => {
    const [categories, setCategories] = useState([]);
    const initialFormData = {
        name: '',
        categoryId: '',
        currentPrice: '',
        description: '',
        image: null,
    };
    STORES.forEach(store => {
        initialFormData[`sourceUrl_${store.id}`] = '';
    });
    const [formData, setFormData] = useState(initialFormData);

    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        const fetchCategories = async () => { setError(''); try { const response = await axios.get('http://localhost:5000/api/categories'); setCategories(response.data || []); } catch (err) { console.error('AddProductForm: Ошибка при загрузке категорий:', err.response || err); setError('Не удалось загрузить категории.'); } }; fetchCategories();
    }, []);

    const handleInputChange = (event) => {
        const { name, value } = event.target;
        setFormData((prevData) => ({ ...prevData, [name]: value }));
        setError('');
        setSuccess('');
    };

    const handleFileChange = (event) => {
        const file = event.target.files ? event.target.files[0] : null;
        setFormData((prevData) => ({ ...prevData, image: file }));
        setError('');
        setSuccess('');
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');
        setSuccess('');
        setLoading(true);

        if (!formData.categoryId) { setError("Пожалуйста, выберите категорию."); setLoading(false); return; }
        if (!formData.image) { setError("Пожалуйста, выберите файл изображения."); setLoading(false); return; }

        try {
            const data = new FormData();
            data.append('name', formData.name);
            data.append('categoryId', formData.categoryId);
            data.append('currentPrice', formData.currentPrice);
            data.append('description', formData.description);
            data.append('image', formData.image);

            STORES.forEach(store => {
                const urlKey = `sourceUrl_${store.id}`;
                const urlValue = formData[urlKey]?.trim();
                if (urlValue) {
                    data.append(urlKey, urlValue);
                    console.log(`Appending URL: ${urlKey} = ${urlValue}`);
                }
            });

            const token = localStorage.getItem('token');
            if (!token) { throw new Error('Вы не авторизованы. Пожалуйста, войдите.'); }

            await axios.post('http://localhost:5000/api/products/add', data, {
                headers: { 'Authorization': `Bearer ${token}` },
            });

            setSuccess('Продукт успешно добавлен!');
            if (onProductAdded) { onProductAdded(); }

            setFormData(initialFormData);
            const fileInput = document.querySelector('input[type="file"][name="image"]');
            if (fileInput) { fileInput.value = ''; }

        } catch (error) {
            let displayMessage = 'Ошибка при добавлении продукта.'; console.error('AddProductForm: Ошибка при добавлении продукта (Full Error):', error); if (error.response) { console.error('AddProductForm: Backend Response Error Data:', error.response.data); const responseData = error.response.data; if (typeof responseData === 'string' && responseData.length > 0) { displayMessage = responseData; } else if (typeof responseData === 'object' && responseData !== null && responseData.message) { displayMessage = responseData.message; } else if (typeof responseData === 'object' && responseData !== null) { try { displayMessage = JSON.stringify(responseData); } catch (e) { /* ignore */ } } else { displayMessage = `Ошибка сервера: ${error.response.status}`; } } else if (error.request) { displayMessage = 'Ошибка сети или сервер недоступен.'; } else if (error.message) { displayMessage = error.message; } setError(displayMessage);
        } finally {
            setLoading(false);
        }
    };

    return (
        <form className={styles.formContainer} onSubmit={handleSubmit} noValidate>
            {loading && <p style={{ color: 'gray', textAlign: 'center', margin: '10px 0' }}>Загрузка...</p>}
            {error && <div style={{ minHeight: '1.2em', margin: '10px 0' }}><p className={styles.error}>{error}</p></div>}
            {success && <div style={{ minHeight: '1.2em', margin: '10px 0' }}><p className={styles.success}>{success}</p></div>}

            <div className={styles.formGroup}> <label htmlFor="add-product-name">Название:</label> <input type="text" id="add-product-name" name="name" className={styles.inputField} value={formData.name} onChange={handleInputChange} required disabled={loading}/> </div>
            <div className={styles.formGroup}> <label htmlFor="add-product-category">Категория:</label> <select id="add-product-category" name="categoryId" className={styles.inputField} value={formData.categoryId} onChange={handleInputChange} required disabled={loading}> <option value="">Выберите категорию</option> {categories.map((category) => (<option key={category.id} value={category.id}>{category.name}</option> ))} </select> </div>
            <div className={styles.formGroup}> <label htmlFor="add-product-price">Начальная Цена*:</label> <input type="number" id="add-product-price" name="currentPrice" className={styles.inputField} value={formData.currentPrice} onChange={handleInputChange} required min="0" step="0.01" placeholder="0.00" disabled={loading}/> <small>*Будет обновляться парсером</small> </div>
            <div className={styles.formGroup}> <label htmlFor="add-product-description">Описание:</label> <textarea id="add-product-description" name="description" className={styles.inputField} value={formData.description} onChange={handleInputChange} required rows={4} disabled={loading}/> </div>

            <fieldset className={styles.fieldset}>
                <legend className={styles.legend}>URL Источников (необязательно, но нужен хотя бы 1 для парсинга)</legend>
                {STORES.map(store => (
                    <div className={styles.formGroup} key={store.id}>
                        <label htmlFor={`add-product-sourceUrl_${store.id}`}>{store.name}:</label>
                        <input
                            type="url"
                            id={`add-product-sourceUrl_${store.id}`}
                            name={`sourceUrl_${store.id}`}
                            className={styles.inputField}
                            value={formData[`sourceUrl_${store.id}`]}
                            onChange={handleInputChange}
                            placeholder={`https://...${store.id}...`}
                            disabled={loading}
                        />
                    </div>
                ))}
            </fieldset>

            <div className={styles.formGroup}> <label htmlFor="add-product-image">Изображение:</label> <input type="file" id="add-product-image" name="image" className={styles.inputField} accept="image/png, image/jpeg, image/webp" onChange={handleFileChange} required disabled={loading}/> </div>

            <button type="submit" className={styles.submitButton} disabled={loading}> {loading ? 'Добавление...' : 'Добавить товар'} </button>
        </form>
    );
};

export default AddProductForm;