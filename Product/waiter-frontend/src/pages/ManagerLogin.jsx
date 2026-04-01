import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './ManagerLogin.css';

// Manager login page component
function ManagerLogin() {
    const navigate = useNavigate();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080' : '');

    const handleSubmit = (e) => {
        e.preventDefault();

        const doLogin = async () => {
            setError('');
            setIsLoading(true);
            try {
                const response = await fetch(`${API_BASE_URL}/auth/login`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({ username, password }),
                });

                if (!response.ok) {
                    setError('Login failed. Check username/password.');
                    return;
                }

                const data = await response.json();
                if (data?.token) {
                    localStorage.setItem('managerToken', data.token);
                    const managerName = data?.userInfoDto?.name || 'Manager';
                    localStorage.setItem('managerName', managerName);
                    const uid = data?.userInfoDto?.id;
                    if (uid != null && uid !== '') {
                        localStorage.setItem('managerUserId', String(uid));
                    }
                    const email = data?.userInfoDto?.email;
                    if (email) {
                        localStorage.setItem('managerEmail', email);
                    }
                }

                navigate('/manager-dashboard');
            } catch (err) {
                setError('Could not connect to backend.');
            } finally {
                setIsLoading(false);
            }
        };

        doLogin();
    };

    return (
        <div className="manager-login-container">
            <div className="manager-login-wrapper">
                <div className="manager-login-box">
                    <div className="manager-logo-container">
                        <img src={`${import.meta.env.BASE_URL}yumlogo.png`} alt="YUM Logo" className="manager-login-restaurant-logo" />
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

                        {error ? (
                            <p style={{ color: '#FFD6D6', margin: 0, fontFamily: 'Arial, sans-serif', fontSize: '0.9rem' }}>
                                {error}
                            </p>
                        ) : null}

                        <button type="submit" className="manager-login-btn" disabled={isLoading}>
                            {isLoading ? 'LOGGING IN...' : 'MANAGER LOG IN'}
                        </button>
                    </form>
                </div>
            </div>
        </div>
    );
}

export default ManagerLogin;

