import React from "react";
import { Link } from "react-router-dom";
import styles from "./SignUpButton.module.css";

const SignUpButton = () => {
  return (
    <Link to="/signUp"> 
      <button className={styles.signUpButton}>
        <img
          src="https://cdn.builder.io/api/v1/image/assets/TEMP/1d4566a0a6bbeac68e6a5bf20911233a6fdff34d081cacd4a078666866642982?placeholderIfAbsent=true&apiKey=2432cc90c40243b7ae396dad7fc5ebe1"
          alt=""
          className={styles.icon}
          aria-hidden="true"
        />
        <span className={styles.buttonText}>Вход / Регистрация</span>
      </button>
    </Link>
  );
};

export default SignUpButton;
