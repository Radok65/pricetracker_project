import React, { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import axios from 'axios';
import { FaHeart, FaRegHeart } from 'react-icons/fa';
import styles from './ProductPage.module.css';
import { Chart, registerables } from 'chart.js';
import 'chartjs-adapter-date-fns';
import { ru } from 'date-fns/locale';

Chart.register(...registerables);

const STORE_NAMES = {
    onliner: 'Onliner.by',
    '21vek': '21vek.by',
    '5element': '5 Элемент',
    electrosila: 'Электросила',
    amdby: 'AMD.by',
    newtown: 'Newtown.by',
    manual_admin: 'Админ (вручную)',
};
const getStoreName = (storeId) => {
    return STORE_NAMES[storeId?.toLowerCase()] || storeId || 'Неизвестный';
};

const getLatestPricesBySource = (priceHistoryBySource) => {
    const latestPrices = {};
    if (!priceHistoryBySource || typeof priceHistoryBySource !== 'object') return latestPrices;

    for (const storeId in priceHistoryBySource) {
        const history = priceHistoryBySource[storeId];
        if (Array.isArray(history) && history.length > 0) {
            const latestEntry = history.reduce((latest, entry) => {
                const entryDate = new Date(entry.date).getTime();
                const latestDate = latest ? new Date(latest.date).getTime() : 0;
                return (!latest || entryDate > latestDate) ? entry : latest;
            }, null);
            if (latestEntry) latestPrices[storeId] = latestEntry;
        }
    }
    return latestPrices;
};


const ProductPage = () => {
    const { id: routeProductId } = useParams();
    const navigate = useNavigate();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [actionLoading, setActionLoading] = useState(false);
    const [error, setError] = useState('');
    const [isTracked, setIsTracked] = useState(false);
    const [reviews, setReviews] = useState([]);
    const [comment, setComment] = useState('');
    const [rating, setRating] = useState(1);
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    const chartInstanceRef = useRef(null);
    const canvasRef = useRef(null);

    useEffect(() => {
        setProduct(null); setLoading(true); setError(''); setReviews([]); setIsTracked(false);
        setIsAuthenticated(!!localStorage.getItem('token'));

        if (!routeProductId) { setError('Не удалось определить ID продукта.'); setLoading(false); return; }
        let isMounted = true;

        const fetchProductData = async () => {
            try {
                const productResponse = await axios.get(`http://localhost:5000/api/products/${routeProductId}`);
                if (!isMounted) return;
                if (!productResponse.data) throw new Error("Продукт не найден (пустой ответ).");
                setProduct(productResponse.data);

                try {
                    const reviewsResponse = await axios.get(`http://localhost:5000/api/reviews/${routeProductId}`);
                    if (isMounted) setReviews(Array.isArray(reviewsResponse.data) ? reviewsResponse.data : []);
                } catch (reviewsError) {
                    if (isMounted) setError(prev => (prev ? prev + '; ' : '') + 'Не удалось загрузить отзывы.');
                    console.error("ProductPage: Ошибка при загрузке отзывов:", reviewsError.response || reviewsError);
                }

                const token = localStorage.getItem('token');
                const userId = localStorage.getItem('userId');
                if (token && userId && isMounted) {
                    setIsAuthenticated(true);
                    try {
                        const watchlistResponse = await axios.get(`http://localhost:5000/api/auth/users/${userId}/watchlist`, { headers: { Authorization: `Bearer ${token}` } });
                        if (isMounted && Array.isArray(watchlistResponse.data)) {
                            const isTrackedCheck = watchlistResponse.data.some(item => item && String(item.id) === String(routeProductId));
                            setIsTracked(isTrackedCheck);
                        }
                    } catch (watchlistError) {
                        if (isMounted) setError(prev => (prev ? prev + '; ' : '') + 'Не удалось проверить статус отслеживания.');
                        console.error("ProductPage: Ошибка при загрузке watchlist:", watchlistError.response || watchlistError);
                    }
                } else {
                    if (isMounted) setIsAuthenticated(false);
                }
            } catch (error) {
                if (!isMounted) return;
                console.error('ProductPage: КРИТИЧЕСКАЯ Ошибка при загрузке продукта:', error.response || error);
                let errorMsg = 'Не удалось загрузить продукт.';
                if (error.response) { errorMsg += ` Код ошибки: ${error.response.status}.`; const responseData = error.response.data; if (typeof responseData === 'string' && responseData) { errorMsg += ` ${responseData}`; } else if (responseData?.message) { errorMsg += ` ${responseData.message}`; }} else { errorMsg += ` ${error.message || ''}`; }
                setError(errorMsg.replace('Request failed with status code 403', 'Доступ запрещен (403)'));
                setProduct(null);
            } finally {
                if (isMounted) setLoading(false);
            }
        };
        fetchProductData();
        return () => { isMounted = false; if (chartInstanceRef.current) { chartInstanceRef.current.destroy(); chartInstanceRef.current = null; } };
    }, [routeProductId]);

    useEffect(() => {
        if (product && product.priceHistoryBySource && Object.keys(product.priceHistoryBySource).length > 0 && canvasRef.current) {
            if (chartInstanceRef.current) { chartInstanceRef.current.destroy(); }
            const ctx = canvasRef.current.getContext('2d');
            const datasets = [];
            const colors = ['rgba(75, 192, 192, 1)', 'rgba(255, 99, 132, 1)', 'rgba(54, 162, 235, 1)', 'rgba(255, 206, 86, 1)', 'rgba(153, 102, 255, 1)', 'rgba(255, 159, 64, 1)'];
            let colorIndex = 0;

            for (const storeId in product.priceHistoryBySource) {
                const history = product.priceHistoryBySource[storeId];
                if (Array.isArray(history) && history.length > 0) {
                    const sortedHistory = history.filter(e => e.date && e.price != null).sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime());
                    if (sortedHistory.length === 0) continue;

                    const significantDataPoints = [];
                    let lastPushedPrice = null;

                    sortedHistory.forEach((entry, index) => {
                        const currentPriceNum = Number(entry.price);
                        if (index === 0 || currentPriceNum !== lastPushedPrice) {
                            significantDataPoints.push({ x: new Date(entry.date).getTime(), y: currentPriceNum });
                            lastPushedPrice = currentPriceNum;
                        }
                    });

                    if (sortedHistory.length > 0 && significantDataPoints.length > 0) {
                        const lastOriginalEntry = sortedHistory[sortedHistory.length - 1];
                        const lastSignificantPoint = significantDataPoints[significantDataPoints.length - 1];
                        const lastOriginalEntryTime = new Date(lastOriginalEntry.date).getTime();

                        if (lastOriginalEntryTime > lastSignificantPoint.x) {
                            if (Number(lastOriginalEntry.price) === lastSignificantPoint.y) {
                                significantDataPoints.push({ x: lastOriginalEntryTime, y: lastSignificantPoint.y });
                            } else if (significantDataPoints.length === 0 || Number(lastOriginalEntry.price) !== lastSignificantPoint.y){
                                significantDataPoints.push({ x: lastOriginalEntryTime, y: Number(lastOriginalEntry.price) });
                            }
                        } else if (significantDataPoints.length === 0 && sortedHistory.length > 0) {
                            significantDataPoints.push({x: new Date(sortedHistory[0].date).getTime(), y: Number(sortedHistory[0].price)});
                        }
                    }
                    if (significantDataPoints.length === 1 && sortedHistory.length > 1) {
                        const lastOriginalEntry = sortedHistory[sortedHistory.length - 1];
                        if (new Date(lastOriginalEntry.date).getTime() > significantDataPoints[0].x) {
                            significantDataPoints.push({
                                x: new Date(lastOriginalEntry.date).getTime(),
                                y: significantDataPoints[0].y
                            });
                        }
                    }

                    if (significantDataPoints.length > 0) {
                        datasets.push({
                            label: getStoreName(storeId), data: significantDataPoints,
                            borderColor: colors[colorIndex % colors.length],
                            backgroundColor: colors[colorIndex % colors.length].replace('1)', '0.1)'),
                            tension: 0,
                            pointRadius: 3, pointHoverRadius: 5, fill: false,
                        });
                        colorIndex++;
                    }
                }
            }

            if (datasets.length > 0) {
                chartInstanceRef.current = new Chart(ctx, {
                    type: 'line', data: { datasets: datasets },
                    options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: true, labels: { color: '#ffffff' } }, tooltip: { mode: 'index', intersect: false } }, scales: { x: { type: 'time', time: { unit: 'day', tooltipFormat: 'dd.MM.yyyy HH:mm', adapters: { date: { locale: ru } } }, ticks: { color: '#ffffff', source: 'auto', maxRotation: 0, autoSkip: true, autoSkipPadding: 20, maxTicksLimit: 7 } }, y: { beginAtZero: false, ticks: { color: '#ffffff' } } }, interaction: { mode: 'nearest', axis: 'x', intersect: false },
                    }
                });
            } else { if (chartInstanceRef.current) { chartInstanceRef.current.destroy(); chartInstanceRef.current = null; } console.warn("ProductPage: Нет данных для построения графика после фильтрации."); }
        } else { if (chartInstanceRef.current) { chartInstanceRef.current.destroy(); chartInstanceRef.current = null; } }
    }, [product]);

    const handleTrack = async () => {
        setActionLoading(true);
        try {
            const token = localStorage.getItem('token');
            const userId = localStorage.getItem('userId');

            if (!token || !userId) {
                alert('Пожалуйста, войдите, чтобы отслеживать продукты.');
                navigate('/signIn');
                setActionLoading(false);
                return;
            }
            if (!routeProductId) {
                alert('ID продукта не определен.');
                setActionLoading(false);
                return;
            }

            if (isTracked) {
                await axios.delete(
                    `http://localhost:5000/api/auth/users/${userId}/watchlist/${routeProductId}`,
                    { headers: { Authorization: `Bearer ${token}` } }
                );
            } else {
                await axios.post(
                    `http://localhost:5000/api/auth/users/${userId}/watchlist`,
                    { productId: routeProductId },
                    { headers: { Authorization: `Bearer ${token}` } }
                );
            }
            setIsTracked(!isTracked);
        } catch (e) {
            console.error('Ошибка при изменении статуса отслеживания:', e.response || e);
            alert(`Ошибка: ${e.response?.data?.message || e.response?.data || 'Не удалось обновить статус отслеживания.'}`);
        } finally {
            setActionLoading(false);
        }
    };

    const handleReviewSubmit = async (e) => {
        e.preventDefault();
        setActionLoading(true);
        try {
            const token = localStorage.getItem('token');
            if (!token) {
                alert('Пожалуйста, войдите, чтобы оставить отзыв.');
                navigate('/signIn');
                setActionLoading(false);
                return;
            }
            if (!routeProductId) {
                alert('ID продукта не определен для отзыва.');
                setActionLoading(false);
                return;
            }
            const response = await axios.post(
                `http://localhost:5000/api/reviews/${routeProductId}`,
                { comment, rating, productId: routeProductId },
                { headers: { Authorization: `Bearer ${token}` } }
            );

            if (response.data && response.data.id) {
                setReviews(prevReviews => [response.data, ...prevReviews]);
                setComment('');
                setRating(1);
            } else {
                console.error("ProductPage: Некорректный ответ при добавлении отзыва:", response.data);
                alert('Получен некорректный ответ от сервера после добавления отзыва.');
            }
        } catch (e) {
            console.error('Ошибка при отправке отзыва:', e.response || e);
            alert(`Ошибка: ${e.response?.data?.message || e.response?.data || 'Не удалось отправить отзыв.'}`);
        } finally {
            setActionLoading(false);
        }
    };

    if (loading && !product) return <div className={styles.pageContainer}><p className={styles.loading}>Загрузка...</p></div>;
    if (error && !product) return <div className={styles.pageContainer}><p className={styles.error}>Ошибка: {error}</p></div>;
    if (!loading && !product) return <div className={styles.pageContainer}><p className={styles.loading}>Продукт не найден.</p></div>;

    const latestPricesBySource = getLatestPricesBySource(product?.priceHistoryBySource);

    return (
        <div className={styles.productPage}>
            {error && (error.includes("отзывы") || error.includes("отслеживания")) && <p className={styles.warning}>Предупреждение: {error}</p> }
            <div className={styles.productDetails}>
                <img src={product.image ? `http://localhost:5000${product.image}` : '/img/placeholder.png'} alt={product.name || ''} className={styles.productImage} />
                <div className={styles.productInfo}>
                    <h1>{product.name || 'Название продукта'}</h1>
                    <div className={styles.priceInfo}>
                        <span className={styles.bestPriceLabel}>Лучшая цена: </span>
                        <span className={styles.bestPriceValue}>{product.currentPrice != null ? `${product.currentPrice} BYN` : 'Нет данных'}</span>
                        {product.bestPriceSource && product.currentPrice != null && <span className={styles.bestPriceSource}> (в {getStoreName(product.bestPriceSource)})</span>}
                    </div>
                    <p>{product.description || 'Описание отсутствует.'}</p>
                    {isAuthenticated && ( <button className={styles.trackButton} onClick={handleTrack} disabled={actionLoading}> {isTracked ? <FaHeart color="red"/> : <FaRegHeart />} {isTracked ? ' В отслеживаемом' : ' Отслеживать'} </button> )}
                </div>
                <button className={styles.backButton} onClick={() => navigate('/marketplace')}>Вернуться в каталог</button>
            </div>

            <div className={styles.storePricesSection}>
                <h2>Цены в магазинах:</h2>
                {Object.keys(latestPricesBySource).length > 0 ? (
                    <ul className={styles.storePriceList}>
                        {Object.entries(latestPricesBySource).sort(([, a], [, b])=>(Number(a?.price) ?? Infinity) - (Number(b?.price) ?? Infinity)).map(([storeId, entry]) => (
                            <li key={storeId} className={styles.storePriceItem}>
                                <span className={styles.storeName}>{getStoreName(storeId)}:</span>
                                <strong className={styles.storePrice}>{entry.price != null ? `${entry.price} BYN` : '---'}</strong>
                                <span className={styles.storePriceDate}>{entry.date ? ` (на ${new Date(entry.date).toLocaleDateString()})` : ''}</span>
                                {product.sources?.find(s => s.storeId === storeId)?.url && ( <a href={product.sources.find(s => s.storeId === storeId).url} target="_blank" rel="noopener noreferrer" className={styles.storeLink}> Перейти </a> )}
                            </li>
                        ))}
                    </ul>
                ) : (<p>Нет актуальных данных о ценах в магазинах.</p>)}
            </div>

            <div className={styles.chartSection}>
                <h2>График изменения цен</h2>
                {(product?.priceHistoryBySource && Object.keys(product.priceHistoryBySource).length > 0) ? (
                    <div className={styles.chartContainer}>
                       <canvas ref={canvasRef}></canvas>
                    </div>
                ) : (<p>Нет данных для построения графика.</p>)}
            </div>

            <div className={styles.reviewsSection}>
                <h2>Отзывы</h2>
                {isAuthenticated && (
                    <form onSubmit={handleReviewSubmit} className={styles.reviewForm}>
                        <h3>Оставить отзыв</h3>
                        <textarea value={comment} onChange={(e) => setComment(e.target.value)} required disabled={actionLoading} className={styles.reviewTextarea} placeholder="Ваш отзыв..." />
                        <div className={styles.ratingSubmitRow}>
                            <select value={rating} onChange={(e) => setRating(Number(e.target.value))} disabled={actionLoading} className={styles.reviewSelect}>
                                {[1, 2, 3, 4, 5].map(v => <option key={v} value={v}>{v} ★</option>)}
                            </select>
                            <button type="submit" className={styles.reviewSubmitButton} disabled={actionLoading}>{actionLoading ? 'Отправка...' : 'Добавить отзыв'}</button>
                        </div>
                    </form>
                )}
                {!isAuthenticated && <p>Пожалуйста, <Link to="/signIn">войдите</Link>, чтобы оставить отзыв.</p>}
                <div className={styles.reviewsList}>
                    {reviews.length > 0 ? (
                        reviews.map((review) => (
                            <div key={review.id} className={styles.review}>
                                <p><strong>{review.userName || 'Аноним'}</strong> ({review.rating} ★)</p>
                                <p>{review.comment}</p>
                                <p className={styles.reviewDate}>{review.createdAt ? new Date(review.createdAt).toLocaleDateString() : ''}</p>
                            </div>
                        ))
                    ) : (
                        isAuthenticated && <p>Отзывов пока нет.</p>
                    )}
                </div>
            </div>
        </div>
    );
};

export default ProductPage;