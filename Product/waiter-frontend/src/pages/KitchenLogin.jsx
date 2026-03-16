import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './KitchenLogin.css';

// Kitchen login page component
function KitchenLogin() {
    const navigate = useNavigate();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    const handleSubmit = (e) => {
        e.preventDefault();
        // TODO: Add authentication logic here
        console.log('Login attempt:', { username, password });
        // Temporarily navigate to kitchen dashboard (authentication not implemented yet)
        navigate('/kitchen-dashboard');
    };

    return (
        <div className="kitchen-login-container">
            <div className="kitchen-login-wrapper">
                <div className="kitchen-login-box">
                <div className="kitchen-logo-container">
                    <img src={`${import.meta.env.BASE_URL}yumlogo.png`} alt="YUM Logo" className="kitchen-restaurant-logo" />
                </div>
                <h2 className="kitchen-login-page-title">Kitchen Login</h2>

                <form className="kitchen-login-form" onSubmit={handleSubmit}>
                    <div className="kitchen-form-group">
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

                    <div className="kitchen-form-group">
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

                    <button type="submit" className="kitchen-login-btn">LOG IN</button>
                </form>
                </div>
            </div>
        </div>
    );
}

export default KitchenLogin;

