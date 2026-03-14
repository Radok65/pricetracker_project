import React from 'react';
import { Link, useLocation } from 'react-router-dom'; 
import styles from './NavigationComponent.module.css';
import SignUpButton from '../SignUpButton/SignUpButton';
import logo from '../../Assets/logo2.png';

const NavigationComponent = ({ isAuthenticated, setIsAuthenticated }) => {
  const location = useLocation();

  React.useEffect(() => {
    if (location.hash === '#about') {
      const aboutSection = document.getElementById('about');
      if (aboutSection) {
        aboutSection.scrollIntoView({ behavior: 'smooth' });
      }
    }
  }, [location]);

  const handleLogout = () => {
    localStorage.removeItem('token');
    setIsAuthenticated(false);
  };

  return (
    <header className={styles.navigation}>
      <div className={styles.navLogo}>
        <Link to="/">
          <img 
            loading="lazy" 
            src={logo} 
            className={styles.logoImage} 
            alt="Company Logo" 
          />
        </Link>
        <span className={styles.siteName}>PriceTracker</span>
      </div>
      <nav className={styles.navMenu}>
        {isAuthenticated && (
          <Link to="/marketplace" className={styles.navItem}>
            Каталог товаров
          </Link>
        )}
        <Link to="#about" className={styles.navItem}>
          О нас
        </Link>
        {isAuthenticated ? (
          <>
            <Link to="/profile" className={styles.profile_exit}>Личный кабинет</Link>
            <button onClick={handleLogout} className={styles.profile_exit}>Выход</button>
          </>
        ) : (
          <SignUpButton className={styles.profile_exit}/>
        )}
      </nav>
    </header>
  );
};

export default NavigationComponent;
