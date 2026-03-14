import React from 'react';
import ProductCard from '../Product/ProductCard';
import styles from './Category.module.css';

const Category = ({ category }) => {
  if (!category || !category.products) {
    console.warn("Category component received invalid category prop:", category);
    return null;
  }

  return (
    <div className={styles.categoryContainer}>
      <h2 className={styles.categoryTitle}>{category.name || 'Безымянная категория'}</h2>

      <div className={styles.productsGrid}>
        {category.products.length > 0 ? (
          category.products.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))
        ) : (
          <p className={styles.noProducts}>Нет доступных продуктов в этой категории.</p>
        )}
      </div>
    </div>
  );
};

export default Category;