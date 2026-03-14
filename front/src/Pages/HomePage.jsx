import NavigationComponent from '../components/NavigationComponent/NavigationComponent.jsx'; 
import HeroSection from '../components/HeroSection/HeroSection.jsx';
import TrendingCollection from '../components/TrendingCollection/TrendingCollection.jsx';
import HowItWorks from '../components/HowItWorks/HowItWorks.jsx';
import Footer from '../components/Footer/Footer.jsx';
import "./HomePage.module.css";

function HomePage({ isAuthenticated, setIsAuthenticated }) {
  return (
    <div className="App">
      <NavigationComponent 
        isAuthenticated={isAuthenticated} 
        setIsAuthenticated={setIsAuthenticated} 
      />
      <HeroSection />
      <TrendingCollection />
      <HowItWorks />
      <Footer />
    </div>
  );
}

export default HomePage;
