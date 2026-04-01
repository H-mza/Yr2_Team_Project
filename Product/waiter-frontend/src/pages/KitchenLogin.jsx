import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './KitchenLogin.css';
import { loginKitchen } from '../services/kitchenAuthService';

// Kitchen login page component
function KitchenLogin() {
    const navigate = useNavigate();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        if (!email.trim() || !password) {
            setError('Please enter your email and password.');
            return;
        }

        try {
            setIsLoading(true);
            const data = await loginKitchen(email, password);
            sessionStorage.setItem('token', data.token);
            sessionStorage.setItem('userEmail', data.userInfoDto?.email || email.trim());
            sessionStorage.setItem('userId', data.userInfoDto?.id);
            sessionStorage.setItem('userName', data.userInfoDto?.name || 'Kitchen User');
            sessionStorage.setItem('userRoles', JSON.stringify(data.userInfoDto?.roles || []));
            navigate('/kitchen-dashboard');
        } catch (err) {
            setError(err.message || 'Login failed.');
        } finally {
            setIsLoading(false);
        }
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
                        <label htmlFor="email">Email:</label>
                        <input
                            type="email"
                            id="email"
                            name="email"
                            placeholder="Enter email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <div className="kitchen-form-group">
                        <label htmlFor="password">Password:</label>
                        <input
                            type="password"
                            id="password"
                            name="password"
                            placeholder="Enter password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                    </div>

                    {error && <p className="kitchen-form-message kitchen-form-error">{error}</p>}

                    <button type="submit" className="kitchen-login-btn" disabled={isLoading}>
                        {isLoading ? 'PLEASE WAIT...' : 'LOG IN'}
                    </button>
                </form>
                </div>
            </div>
        </div>
    );
}

export default KitchenLogin;

