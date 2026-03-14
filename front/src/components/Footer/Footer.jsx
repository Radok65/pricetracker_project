import icon from '../../Assets/logo2.png'
import React from "react";
import styles from "./Footer.module.css";
import SocialIcon from "./SocialIcon";
import { Link } from 'react-router-dom';


const socialIcons = [
  {
    src: "https://cdn.builder.io/api/v1/image/assets/TEMP/60bf432c5e654fcfb434582f5724b05a36bb4f25581af046aec9902dff0cc0b3?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1",
    alt: "Discord icon",
  },
  {
    src: "https://cdn.builder.io/api/v1/image/assets/TEMP/824e46aa7d8d4d72354d2f712f9909b799c8c092d6eb36696abf722d121c1c18?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1",
    alt: "YouTube icon",
  },
 
  {
    src: "https://cdn.builder.io/api/v1/image/assets/TEMP/93053e6f217f5eabd18ded8b1598233149395b4153f85c21fcf6a2c7270526b9?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1",
    alt: "Instagram icon",
  },
];



function Footer() {
  return (
    <footer id="about" className={styles.footer}>
      <div className={styles.footerInfo}>
        <div className={styles.nftMarketplaceInfo}>
          <div className={styles.brandInfo}>
          <Link to="/"> {}
            <span><img
              loading="lazy"
              src={icon} 
              alt="PriceTracker icon"
              className={styles.logoImage}
            /></span>
            </Link>
            <span className={styles.name}>PriceTracker</span>
          </div>
          <div className={styles.additionalInfo}>
            <p className={styles.description}>
              pavel.shiltsev@gmail.com
              pricetracker@gmail.com
            </p>
            
            
          </div>
        </div>
        
        <section className={styles.subscribeSection}>
          <div className={styles.subscribeInfo}>
          <div className={styles.communityInfo}>
          <p className={styles.description}>
              Связывайтесь с нами по почте или через социальные сети
            </p>
              <h3 className={styles.communityTitle}>Социальные сети</h3>
              <div className={styles.socialIcons}>
                {socialIcons.map((icon, index) => (
                  <SocialIcon key={index} src={icon.src} alt={icon.alt} />
                ))}
              </div>
            </div>
          </div>
        </section>
      </div>
      <div className={styles.footerBottom}>
        <hr className={styles.divider} />
        <p className={styles.copyright}>
          Ⓒ PriceTracker 2025
        </p>
      </div>
    </footer>
  );
}

export default Footer;
