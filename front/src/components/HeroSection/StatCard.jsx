
import React from "react";
import styles from "./HeroSection.module.css";

const StatCard = ({ value, label }) => (
  <div className={styles.statCard}>
    <div className={styles.statValue}>{value}</div>
    <div className={styles.statLabel}>{label}</div>
  </div>
);

export default StatCard;
