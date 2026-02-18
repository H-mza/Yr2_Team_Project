import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { handleLogin as handleLoginService, handleRegister as handleRegisterService } from '../services/loginService';
import './CustomerLogin.css';

// Customer login/register page component
function CustomerLogin() {
    const navigate = useNavigate();
    const [isRegistering, setIsRegistering] = useState(false);
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [name, setName] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [error, setError] = useState('');

    const onLoginSubmit = (e) => {
        handleLoginService(e, email, password, setError, navigate);
    };

    const onRegisterSubmit = (e) => {
        handleRegisterService(e, name, email, password, confirmPassword, setError, setIsRegistering, setPassword, setConfirmPassword, setName);
    };

    return (
        <div className="customer-login-container">
            <div className="customer-login-wrapper">
                <div className="customer-login-box">
                    <div className="customer-logo-container">
                        <img src="/yumlogo.png" alt="YUM Logo" className="customer-restaurant-logo" />
                    </div>

                    <h2 className="customer-page-title">
                        {isRegistering ? 'Create Account' : 'Customer Login'}
                    </h2>

                    {error && <p className="customer-error-message">{error}</p>}

                    {!isRegistering ? (
                        <form className="customer-login-form" onSubmit={onLoginSubmit}>
                            <div className="customer-form-group">
                                <label htmlFor="email">Email:</label>
                                <input
                                    type="email"
                                    id="email"
                                    placeholder="Enter your email"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    required
                                />
                            </div>

                            <div className="customer-form-group">
                                <label htmlFor="password">Password:</label>
                                <input
                                    type="password"
                                    id="password"
                                    placeholder="Enter your password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    required
                                />
                            </div>

                            <button type="submit" className="customer-login-btn">LOG IN</button>

                            <p className="customer-switch-text">
                                New here?{' '}
                                <button
                                    type="button"
                                    className="customer-switch-btn"
                                    onClick={() => { setIsRegistering(true); setError(''); }}
                                >
                                    Create an account
                                </button>
                            </p>
                        </form>
                    ) : (
                        <div>Register form will go here</div>
                    )}
                </div>
            </div>
        </div>
    );
}

export default CustomerLogin;
