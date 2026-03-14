import React from 'react';
import styles from './Header.module.css';
import { Link } from 'react-router-dom';

const navItems = ['На главную'];

function NavLinks() {
  return (
    <div className={styles.navLinks}>
      {navItems.map((item, index) => (
        <Link to="/" key={index} className={styles.link}>
          {item}
        </Link>
      ))}
    </div>
  );
}

export default NavLinks;
