import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './WaiterLogin.css';

// Waiter login page component
function WaiterLogin() {
    const navigate = useNavigate();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    const handleSubmit = (e) => {
        e.preventDefault();
        // TODO: Add authentication logic here
        console.log('Login attempt:', { username, password });
        // Temporarily navigate to waiter dashboard (authentication not implemented yet)
        navigate('/waiter-dashboard');
    };

    return (
        <div className="waiter-login-container">
            <div className="login-wrapper">
                <div className="login-box">
                <div className="logo-container">
                    <img src="/yumlogo.png" alt="YUM Logo" className="restaurant-logo" />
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

