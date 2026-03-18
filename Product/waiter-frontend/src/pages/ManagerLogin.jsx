import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './ManagerLogin.css';

// Manager login page component
function ManagerLogin() {
    const navigate = useNavigate();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    const handleSubmit = (e) => {
        e.preventDefault();

        // TODO: Add authentication logic here (admin JWT + ROLE_ADMIN)
        console.log('Manager login attempt:', { username, password });

        // Temporarily navigate to manager dashboard (authentication not implemented yet)
        navigate('/manager-dashboard');
    };

    return (
        <div className="manager-login-container">
            <div className="manager-login-wrapper">
                <div className="manager-login-box">
                    <div className="manager-logo-container">
                        <img src="/yumlogo.png" alt="YUM Logo" className="manager-login-restaurant-logo" />
                    </div>

                    <h2 className="manager-login-page-title">Manager / Admin Login</h2>

                    <form className="manager-login-form" onSubmit={handleSubmit}>
                        <div className="manager-form-group">
                            <label htmlFor="username">Username:</label>
                            <input
                                type="text"
                                id="username"
                                name="username"
                                placeholder="Enter manager username here"
                                value={username}
                                onChange={(e) => setUsername(e.target.value)}
                            />
                        </div>

                        <div className="manager-form-group">
                            <label htmlFor="password">Password:</label>
                            <input
                                type="password"
                                id="password"
                                name="password"
                                placeholder="Enter manager password here"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                            />
                        </div>

                        <button type="submit" className="manager-login-btn">MANAGER LOG IN</button>
                    </form>
                </div>
            </div>
        </div>
    );
}

export default ManagerLogin;

