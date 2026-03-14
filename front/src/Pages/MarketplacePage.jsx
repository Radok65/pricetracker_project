import React, { useState, useEffect } from 'react';
import axios from 'axios';
import Header from '../components/Marketplace/Header/Header';
import Category from '../components/Marketplace/Categories/Category';
import Footer from '../components/Footer/Footer';

const MarketplacePage = () => {
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchCategoriesWithProducts = async () => {
      setLoading(true);
      setError('');
      try {
        console.log("Marketplace: Загрузка категорий и продуктов...");
        const [categoriesResponse, productsResponse] = await Promise.all([
          axios.get('http://localhost:5000/api/categories'),
          axios.get('http://localhost:5000/api/products')
        ]);

        const categoriesData = categoriesResponse.data || [];
        const productsData = productsResponse.data || [];

        const categoriesWithProducts = categoriesData.map((category) => {
          const categoryIdString = category.id;

          if (!categoryIdString) {
            console.warn(`Marketplace: У категории '${category.name}' отсутствует поле 'id'.`);
            return { ...category, products: [] };
          }

          const filteredProducts = productsData.filter((product) => {
            return product.categoryId === categoryIdString;
          });

          return {
            ...category,
            products: filteredProducts,
          };
        });

        setCategories(categoriesWithProducts);

      } catch (err) {
        console.error('Marketplace: Ошибка при загрузке данных:', err.response || err);
        setError('Не удалось загрузить данные маркетплейса. Пожалуйста, попробуйте позже.');
        setCategories([]);
      } finally {
        setLoading(false);
      }
    };

    fetchCategoriesWithProducts();
  }, []);

  if (loading) {
    return <p style={{ textAlign: 'center', padding: '50px' }}>Загрузка данных...</p>;
  }

  if (error) {
    return <p style={{ textAlign: 'center', padding: '50px', color: 'red' }}>{error}</p>;
  }

  return (
    <div>
      <Header />
      {categories.length > 0 ? (
          categories.map((category) => (
            <Category key={category.id} category={category} />
          ))
      ) : (
        <p style={{ textAlign: 'center', padding: '50px' }}>Категории не найдены.</p>
      )}
      <Footer />
    </div>
  );
};

export default MarketplacePage;