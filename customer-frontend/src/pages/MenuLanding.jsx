import React from 'react';
import './MenuLanding.css';
import {Link} from "react-router-dom"

// Landing page hero section with optional menu navigation
const MenuLanding = ({ onViewMenu }) => {
    // Handle menu button click, falling back to placeholder behavior
    const handleViewMenu = () => {
        if (onViewMenu) {
            // Use provided callback when available
            onViewMenu();
        } else {
            // TODO: Implement navigation once routing is set up
            console.log('Navigate to menu page');
        }
    };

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
                
                {/* Primary button */}
                <button className="menu-button" onClick={handleViewMenu}>
                    View Menu
                </button>
            </div>
        </div>
    );
};

export default MenuLanding;

