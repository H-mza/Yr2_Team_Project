import React from 'react';
import './MenuLanding.css';
import {Link} from "react-router-dom"

// Landing page hero section with optional menu navigation
function MenuLanding() {
  
    return (
        // Full-page layout container
        <div className="menu-landing-container">
            {/* Constrain content width and center items */}
            <div className="container">
                {/* Top heading */}
                <h1 className="header-text">HUNGRY AGAIN?</h1>
                
                {/* Brand logo */}
                <div className="logo-container">
                    <img src="/yumlogo.png" alt="YUM Logo" className="logo-image" />
                </div>
                
                {/* Welcome message */}
                <h2 className="welcome-text">WELCOME</h2>
                {/* Subheading prompt */}
                <p className="ready-text">Ready to eat?</p>
                
                {/* Primary button linking to menu */}
                <Link to="/menu" className='menu-button'>
                    View Menu
                </Link>
            </div>
        </div>
    );
};

export default MenuLanding;

