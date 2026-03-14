import React from "react";
import styles from "./Footer.module.css";

function ExploreLink({ text }) {
  return <li className={styles.exploreLink}>{text}</li>;
}

export default ExploreLink;
