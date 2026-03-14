
import React from "react";
import styles from "./InfoCard.module.css";

function InfoCard({ image, title, description }) {
  return (
    <article className={styles.card}>
      <img loading="lazy" src={image} alt="" className={styles.image} />
      <div className={styles.details}>
        <h3 className={styles.cardTitle}>{title}</h3>
        <p className={styles.description}>{description}</p>
      </div>
    </article>
  );
}

export default InfoCard;
