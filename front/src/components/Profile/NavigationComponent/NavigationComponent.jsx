import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom'; // Добавлен useNavigate
import axios from 'axios';
import styles from './NavigationComponent.module.css';
import SignUpButton from '../../SignUpButton/SignUpButton'; // Убедитесь, что путь верный
import logo from '../../../Assets/logo2.png';

// Вынесем массив для ясности
const navItems = [
  { text: 'Каталог товаров', href: '/marketplace' },
];

// Добавим значение по умолчанию для setWatchlist, если компонент используется где-то еще
const NavigationComponent = ({ isAuthenticated, setIsAuthenticated, setWatchlist = () => {} }) => {
  const [userRole, setUserRole] = useState(null);
  const navigate = useNavigate(); // Hook для навигации

  useEffect(() => {
    const fetchUserRole = async () => {
      const token = localStorage.getItem('token');

      // Запрашиваем роль только если пользователь аутентифицирован И есть токен
      if (isAuthenticated && token) {
        console.log("NAV: Пытаемся получить роль пользователя..."); // Лог для отладки
        try {
          const response = await axios.get('http://localhost:5000/api/auth/me', {
            headers: { Authorization: `Bearer ${token}` },
          });
          console.log("NAV: Ответ от /api/auth/me:", response.data); // Лог для отладки

          // Проверяем, что ответ содержит роль перед установкой
          if (response.data && response.data.role) {
              setUserRole(response.data.role);
              console.log("NAV: Роль установлена:", response.data.role); // Лог для отладки
          } else {
              console.warn("NAV: Ответ /api/auth/me не содержит роль:", response.data);
              setUserRole(null); // Устанавливаем null, если роль не пришла
          }
        } catch (error) {
          console.error('NAV: Ошибка при получении роли:', error.response || error);
          setUserRole(null); // Сбрасываем роль при ошибке
          // Дополнительно: если ошибка 401, возможно, токен просрочен - можно вызвать logout
          if (error.response && error.response.status === 401) {
              // handleLogout(); // Можно раскомментировать для авто-выхода при невалидном токене
          }
        }
      } else {
          // Если не аутентифицирован или нет токена, сбрасываем роль
          // console.log("NAV: Не аутентифицирован / нет токена, сброс роли."); // Лог для отладки
          setUserRole(null);
      }
    };

    fetchUserRole();
    // Добавляем isAuthenticated в зависимости: эффект сработает при логине/логауте
  }, [isAuthenticated]); // <--- ИЗМЕНЕН МАССИВ ЗАВИСИМОСТЕЙ

  // Функция выхода
  const handleLogout = () => {
    console.log("NAV: Выполняется выход..."); // Лог для отладки
    localStorage.removeItem('token');
    localStorage.removeItem('userId'); // Удаляем и userId
    // localStorage.removeItem('role'); // Это не нужно, роль получаем с сервера

    setIsAuthenticated(false); // Обновляем глобальное состояние
    setWatchlist([]); // Очищаем watchlist в родительском компоненте (Profile)
    setUserRole(null); // Сбрасываем локальное состояние роли

    navigate('/'); // Перенаправляем на главную через react-router
    // window.location.href = '/'; // Можно оставить как запасной вариант, если navigate не сработает
  };

  // console.log("NAV: Рендер. isAuthenticated:", isAuthenticated, "userRole:", userRole); // Лог рендера

  return (
    <header className={styles.navigation}>
      {/* Логотип и название */}
      <div className={styles.navLogo}>
        <Link to="/">
          <img loading="lazy" src={logo} className={styles.logoImage} alt="Company Logo" />
        </Link>
        <span className={styles.siteName}>PriceTracker</span>
      </div>

      {/* Меню навигации */}
      <nav className={styles.navMenu}>
        {/* Основные пункты меню */}
        {navItems.map((item, index) => (
          <Link key={index} to={item.href} className={styles.navItem}>
            {item.text}
          </Link>
        ))}

        {/* Условная ссылка на Админ-панель */}
        {/* Сначала проверяем isAuthenticated, потом роль */}
        {isAuthenticated && userRole === 'ADMIN' && (
          <Link to="/admin" className={styles.navItem}>
            Панель администратора
          </Link>
        )}

        {/* Кнопки Вход/Выход/Профиль */}
        {isAuthenticated ? (
          <>
            {/* Ссылка на профиль (если нужна в этой навигации) */}
            {/* <Link to="/profile" className={styles.profile_exit}>Личный кабинет</Link> */}
            <button onClick={handleLogout} className={styles.profile_exit}>
              Выход
            </button>
          </>
        ) : (
          <SignUpButton className={styles.profile_exit} /> // Кнопка Вход/Регистрация
        )}
      </nav>
    </header>
  );
};

export default NavigationComponent;