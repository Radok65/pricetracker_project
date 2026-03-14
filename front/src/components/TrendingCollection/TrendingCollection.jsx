import React from "react";
import styles from "./TrendingCollection.module.css";
import CollectionCard from "./CollectionCard";
import electronicIcon from '../../Assets/icons/electronics.png';
import acsessoriesIcon from '../../Assets/icons/acsessories.png';
import pitanieIcon from '../../Assets/icons/pitanie.png';
import ico1 from '../../Assets/images/laptop_samsung.jpg';
import ico2 from '../../Assets/images/s25uIcon.webp';
import ico3 from '../../Assets/images/tablet_samsung.png';
import ico4 from '../../Assets/images/xiaomi-pil.png';
import ico5 from '../../Assets/images/stiralka_sm.png';
import ico6 from '../../Assets/images/xolodilnik_lg.png';
import ico7 from '../../Assets/images/videokarta_msi.png';
import ico8 from '../../Assets/images/ssd_sm.png';
import ico9 from '../../Assets/images/ram_kingston.png';

const collections = [
  {
    id: 1,
    name: "Электроника",
    artist: "Телефоны, ноутбуки, планшеты",
    mainImage: ico1,
    smallImages: [ico2, ico3],
    additionalNfTs: "...",
    avatarImage: electronicIcon,
  },
  {
    id: 2,
    name: "Бытовая техника",
    artist: "Микроволновки, пылесосы, чайники",
    mainImage: ico5,
    smallImages: [ico4, ico6],
    additionalNfTs: "...",
    avatarImage: acsessoriesIcon,
  },
  {
    id: 3,
    name: "Комплектующие ПК",
    artist: "Видеокарты, ssd, оперативная память",
    mainImage: ico7,
    smallImages: [ico8, ico9],
    additionalNfTs: "...",
    avatarImage: pitanieIcon,
  },
];

function TrendingCollection() {
  return (
    <section className={styles.trendingCollection}>
      <div className={styles.sectionHeadline}>
        <h2 className={styles.heading}>Категории товаров</h2>
        <p className={styles.subhead}>
          Обновление товаров происходит ежедневно
        </p>
      </div>
      <div className={styles.collectionCardRow}>
        {collections.map((collection) => (
          <CollectionCard key={collection.id} {...collection} />
        ))}
      </div>
    </section>
  );
}

export default TrendingCollection;
