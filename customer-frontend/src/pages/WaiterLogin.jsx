import React, { useState } from 'react';
import './WaiterLogin.css';
import yumLogo from '../assets/yumlogo.png';

// Waiter login page component
function WaiterLogin() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    const handleSubmit = (e) => {
        e.preventDefault();
        // TODO: Add authentication logic here
        console.log('Login attempt:', { username, password });
        // Navigate to waiter dashboard or handle login
    };

    return (
        <div className="waiter-login-container">
            <div className="login-wrapper">
                <div className="login-box">
                <div className="logo-container">
                    <img src={yumLogo} alt="YUM Logo" className="restaurant-logo" />
                </div>
                <h2 className="page-title">Waiter Login</h2>
                
                <form className="login-form" onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label htmlFor="username">Username:</label>
                        <input 
                            type="text" 
                            id="username" 
                            name="username" 
                            placeholder="Enter full username here"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                        />
                    </div>
                    
                    <div className="form-group">
                        <label htmlFor="password">Password:</label>
                        <input 
                            type="password" 
                            id="password" 
                            name="password" 
                            placeholder="Enter full password here"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                    </div>
                    
                    <button type="submit" className="login-btn">LOG IN</button>
                </form>
                </div>
            </div>
        </div>
    );
}

export default WaiterLogin;

