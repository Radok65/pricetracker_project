import React from "react";
import styles from "./HowItWorks.module.css";
import InfoCard from "./InfoCard";

const cardData = [
  {
    image:
      "https://cdn.builder.io/api/v1/image/assets/TEMP/f8066b01644877979580f5370d4ed2f57d7ccd779ae5fa0e9226c429f2e05018?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1",
    title: "Экономь свои деньги",
    description:
      "Смотри на рост или падение цен и выбирай наилучший момент для покупки",
  },
  {
    image:
      "https://cdn.builder.io/api/v1/image/assets/TEMP/84dd0af9846d1fe15e997071593cabddd9309b04d7a07fb6031a901a039beb2c?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1",
    title: "Список любимых товаров",
    description:
      "Добавляй товары в отслеживаемое",
  },
  {
    image:
      "https://cdn.builder.io/api/v1/image/assets/TEMP/199bfa2f276589b00791d360793040d488f7e3e124d37689c68cf824c71bdf53?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1",
    title: "Выбирай наилучший товар",
    description:
      "Просматривай похожие товары и выбирай товар с лучшей ценой",
  },
];

function HowItWorks() {
  return (
    <section className={styles.container}>
      <header className={styles.headline}>
        <h2 className={styles.title}>Преимущества</h2>
      </header>
      <div className={styles.cardRow}>
        {cardData.map((card, index) => (
          <InfoCard
            key={index}
            image={card.image}
            title={card.title}
            description={card.description}
          />
        ))}
      </div>
    </section>
  );
}

export default HowItWorks;
