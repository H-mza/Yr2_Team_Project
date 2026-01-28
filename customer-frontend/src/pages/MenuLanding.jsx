import React from 'react';
import './MenuLanding.css';

const MenuLanding = ({ onViewMenu }) => {
    const handleViewMenu = () => {
        if (onViewMenu) {
            onViewMenu();
        } else {
            // TODO: Implement navigation once routing is set up
            console.log('Navigate to menu page');
        }
    };

    return (
        <div className="menu-landing-container">
            <div className="container">
                <h1 className="header-text">HUNGRY AGAIN?</h1>
                
                <div className="logo-container">
                    <div className="logo-placeholder">
                        <span>LOGO<br />PLACEHOLDER</span>
                    </div>
                </div>
                
                <h2 className="yum-text">YUM!</h2>
                <p className="subtitle">JUST ONE MORE</p>
                
                <h2 className="welcome-text">WELCOME</h2>
                <p className="ready-text">Ready to eat?</p>
                
                <button className="menu-button" onClick={handleViewMenu}>
                    View Menu
                </button>
            </div>
        </div>
    );
};

export default MenuLanding;

