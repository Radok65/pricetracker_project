import React from "react";
import styles from "./Footer.module.css";

function SocialIcon({ src, alt }) {
  return (
    <img loading="lazy" src={src} className={styles.socialIcon} alt={alt} />
  );
}

export default SocialIcon;
