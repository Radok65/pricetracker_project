
import React from 'react';
import styles from './NavigationComponent.module.css';

const NavItem = ({ text, href }) => {
  return (
    <a href={href} className={styles.navItem}>
      {text}
    </a>
  );
};

export default NavItem;
