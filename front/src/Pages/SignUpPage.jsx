import React, { useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import styles from './SignUpPage.module.css';
import Footer from '../../src/components/Footer/Footer';

const SignUpPage = ({ setIsAuthenticated }) => {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
  });
  const [isRegister, setIsRegister] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const { name, email, password } = formData;
  const navigate = useNavigate();

  const onChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    setError('');
    setSuccess('');
  }

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      if (isRegister) {
        await axios.post('http://localhost:5000/api/auth/register', formData);
        setLoading(false);
        setSuccess('Регистрация прошла успешно! Теперь вы можете войти.');
        setIsRegister(false);
        setFormData({ name: '', email: '', password: '' });

      } else {
        const res = await axios.post('http://localhost:5000/api/auth/login', { email, password });

        const { token } = res.data;

        if (!token) {
          throw new Error("Токен не получен от сервера");
        }

        localStorage.setItem('token', token);

        const payloadBase64 = token.split('.')[1];
        const payload = JSON.parse(atob(payloadBase64));
        const userId = payload.userId;

        if (!userId) {
          console.error("userId не найден в полезной нагрузке токена:", payload);
          throw new Error("Не удалось извлечь ID пользователя из токена.");
        }
        localStorage.setItem('userId', userId);

        setIsAuthenticated(true);
        setLoading(false);
        navigate('/');

      }
    } catch (err) {
      setLoading(false);
      let displayMessage = 'Произошла непредвиденная ошибка.';

      if (err.response) {
        const responseData = err.response.data;

        if (typeof responseData === 'string' && responseData.length > 0) {
          displayMessage = responseData;
        } else if (typeof responseData === 'object' && responseData !== null && responseData.message) {
          displayMessage = responseData.message;
        } else if (typeof responseData === 'object' && responseData !== null) {
          try {
            displayMessage = JSON.stringify(responseData);
          } catch (e) {
            displayMessage = `Ошибка сервера: ${err.response.status}`;
          }
        } else {
          displayMessage = `Ошибка сервера: ${err.response.status}`;
        }
      } else if (err.request) {
        displayMessage = 'Ошибка сети или сервер недоступен.';
      } else {
        displayMessage = err.message || 'Ошибка при настройке запроса.';
      }

      setError(displayMessage);
    }
  };

  const toggleMode = () => {
    setIsRegister(!isRegister);
    setError('');
    setSuccess('');
  }

  return (
    <div>
      <div className={styles.section}>
        <div className={styles.formContainer}>
          <header className={styles.headlineWrapper}>
            <h2 className={styles.headline}>{isRegister ? 'Регистрация' : 'Вход'}</h2>
          </header>

          {loading && <p style={{ color: 'white', textAlign: 'center', margin: '10px 0' }}>Загрузка...</p>}
          {error && <div style={{ minHeight: '1.2em', margin: '10px 0' }}><p style={{ color: 'red', textAlign: 'center', margin: 0 }}>{error}</p></div>}
          {success && <div style={{ minHeight: '1.2em', margin: '10px 0' }}><p style={{ color: 'lightgreen', textAlign: 'center', margin: 0 }}>{success}</p></div>}

          <form className={styles.form} onSubmit={onSubmit}>
            {isRegister && (
              <div className={styles.inputWrapper}>
                <input
                  type="text"
                  name="name"
                  value={name}
                  onChange={onChange}
                  placeholder="Имя"
                  className={styles.input}
                  required
                  disabled={loading}
                />
              </div>
            )}

            <div className={styles.inputWrapper}>
              <input
                type="email"
                name="email"
                value={email}
                onChange={onChange}
                placeholder="Email"
                className={styles.input}
                required
                disabled={loading}
              />
            </div>

            <div className={styles.inputWrapper}>
              <input
                type="password"
                name="password"
                value={password}
                onChange={onChange}
                placeholder="Пароль"
                className={styles.input}
                required
                minLength={6}
                disabled={loading}
              />
            </div>

            <button type="submit" className={styles.submitButton} disabled={loading}>
              {loading ? 'Обработка...' : (isRegister ? 'Зарегистрироваться' : 'Войти')}
            </button>
          </form>

          <p className={styles.logchoise}>
            {isRegister ? 'Уже зарегистрированы?' : 'Нет аккаунта?'}
            <button type="button" onClick={toggleMode} className={styles.toggleButton} disabled={loading}>
              {isRegister ? 'Войти' : 'Зарегистрироваться'}
            </button>
          </p>
        </div>
      </div>
      <Footer />
    </div>
  );
};

export default SignUpPage;