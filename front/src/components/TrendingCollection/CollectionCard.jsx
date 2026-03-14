
import React from "react";
import styles from "./CollectionCard.module.css";

function CollectionCard({
  name,
  artist,
  mainImage,
  smallImages,
  additionalNfTs,
  avatarImage,
}) {
  return (
    <article className={styles.collectionCard}>
      <div className={styles.photosNumberOfAdditionalNfTs}>
        <img
          loading="lazy"
          src={mainImage}
          alt={`Main image of ${name} collection`}
          className={styles.mainImage}
        />
        <div className={styles.imageRow}>
          {smallImages.map((img, index) => (
            <img
              key={index}
              loading="lazy"
              src={img}
              alt={`Additional image ${index + 1} of ${name} collection`}
              className={styles.smallImage}
            />
          ))}
          <div className={styles.additionalNfTs}>{additionalNfTs}</div>
        </div>
      </div>
      <div className={styles.collectionInfo}>
        <h3 className={styles.collectionName}>{name}</h3>
        <div className={styles.artistCard}>
          <div className={styles.avatar}>
            <img
              loading="lazy"
              src={avatarImage}
              alt={`${artist}'s avatar`}
              className={styles.avatarImage}
            />
          </div>
          <span className={styles.artistName}>{artist}</span>
        </div>
      </div>
    </article>
  );
}

export default CollectionCard;
