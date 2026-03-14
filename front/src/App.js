import './App.css';
import "bootstrap/dist/css/bootstrap.min.css";
import MarketplacePage from './Pages/MarketplacePage.jsx'; 
import HomePage from './Pages/HomePage.jsx';
import SignUpPage from './Pages/SignUpPage.jsx'; 
import Profile from './Pages/Profile.jsx';
import { BrowserRouter as Router, Route, Routes } from 'react-router-dom';
import { useState, useEffect } from 'react';
import AdminPanel from './Pages/AdminPanel.jsx';
import ProductPage from './Pages/ProductPage.jsx';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  useEffect(() => {
    const token = sessionStorage.getItem('token'); 
    if (token) {
      setIsAuthenticated(true);
    }
  },[]);

  return (
    <Router>
      <div className="main-content">
        <Routes>  
          <Route path="/" element={<HomePage isAuthenticated={isAuthenticated} setIsAuthenticated={setIsAuthenticated} />} />
          <Route path="/marketplace" element={<MarketplacePage />} />
          <Route path="/signUp" element={<SignUpPage setIsAuthenticated={setIsAuthenticated} />} />
          <Route path="/profile" element={<Profile isAuthenticated={isAuthenticated} setIsAuthenticated={setIsAuthenticated} /> } />
          <Route path="/admin" element={<AdminPanel />} />    
          <Route path="/product/:id" element={<ProductPage />} />

        </Routes>
      </div>
    </Router>
  );
}

export default App;
