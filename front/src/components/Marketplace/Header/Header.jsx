import React from 'react';
import styles from './Header.module.css';
import NavLinks from './NavLinks';
import logo from '../../../Assets/logo2.png'; 
import trackedico from '../../../Assets/icons/trackedico.png'; 
import { Link } from 'react-router-dom';

function Header() {
  return (
    <header className={styles.header}>
      <div className={styles.headerContent}>
        <div className={styles.logoAndNav}>
          <img src={logo} alt="Company Logo" className={styles.logo} />
          <nav className={styles.nav}>
            <NavLinks />
          </nav>
        </div>
        <div className={styles.searchAndCart}>
         <Link to="/profile" className={styles.trackedLink}>
          <div className={styles.cartContainer}>
             Отслеживаемое
            <img src={trackedico} alt="Tracked Items" className={styles.cartIcon} />
          </div>
          </Link>
        </div>
      </div>
    </header>
  );
}

export default Header;
