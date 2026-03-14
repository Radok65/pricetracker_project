import React, { useState } from 'react';
import NavigationComponent from '../components/Profile/NavigationComponent/NavigationComponent.jsx';
import Watchlist from '../components/Profile/Watchlist';

const Profile = ({ isAuthenticated, setIsAuthenticated }) => {
  const [watchlist, setWatchlist] = useState([]);

  return (
    <div>
      <NavigationComponent
        isAuthenticated={isAuthenticated}
        setIsAuthenticated={setIsAuthenticated}
        setWatchlist={setWatchlist} 
      />
      <main>
        
        <Watchlist
          isAuthenticated={isAuthenticated}
          watchlist={watchlist}
          setWatchlist={setWatchlist}
        />
      </main>
    </div>
  );
};

export default Profile;
