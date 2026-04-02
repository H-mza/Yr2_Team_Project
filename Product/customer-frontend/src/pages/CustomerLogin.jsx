import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { logout, handleLogin as handleLoginService, handleRegister as handleRegisterService } from '../services/loginService';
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
    const [showLoginPassword, setShowLoginPassword] = useState(false);
    const [showRegisterPassword, setShowRegisterPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const togglePasswordVisibility = (setter) => {
        setter((prev) => !prev);
    };

    const onLoginSubmit = (e) => {
        handleLoginService(e, email, password, setError, navigate);
    };

    const onRegisterSubmit = (e) => {
        const emailTemp = email;
        const passwordTemp = password;
        var result = handleRegisterService(e, name, email, password, confirmPassword, setError, setIsRegistering, setPassword, setConfirmPassword, setName);
        if (result) {
            handleLoginService(e, emailTemp, passwordTemp, setError, navigate);
        }
    };

    useEffect(() => {
        logout();
    }, []);

    return (
        <div className="customer-login-container">
            <div className="customer-login-wrapper">
                <div className="customer-login-box">
                    <div className="customer-logo-container">
                        <img src="yumlogo.png" alt="YUM Logo" className="customer-restaurant-logo" />
                    </div>

                    <h2 className="customer-page-title">
                        {isRegistering ? 'Create Account' : 'Customer Login'}
                    </h2>

                    {error && <p className={error.startsWith('✓') ? "customer-success-message" : "customer-error-message"}>{error}</p>}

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
                                <div className="customer-password-field">
                                    <input
                                        type={showLoginPassword ? 'text' : 'password'}
                                        id="password"
                                        placeholder="Enter your password"
                                        value={password}
                                        onChange={(e) => setPassword(e.target.value)}
                                        required
                                    />
                                    <button
                                        type="button"
                                        className="customer-password-toggle-btn"
                                        onClick={() => togglePasswordVisibility(setShowLoginPassword)}
                                        aria-label={showLoginPassword ? 'Hide password' : 'Show password'}
                                        title={showLoginPassword ? 'Hide password' : 'Show password'}
                                    >
                                        <span className="material-symbols-outlined" aria-hidden="true">
                                            {showLoginPassword ? 'visibility' : 'visibility_off'}
                                        </span>
                                    </button>
                                </div>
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
                        <form className="customer-login-form" onSubmit={onRegisterSubmit}>
                            <div className="customer-form-group">
                                <label htmlFor="name">Name:</label>
                                <input
                                    type="text"
                                    id="name"
                                    placeholder="Enter your name"
                                    value={name}
                                    onChange={(e) => setName(e.target.value)}
                                    required
                                />
                            </div>

                            <div className="customer-form-group">
                                <label htmlFor="reg-email">Email:</label>
                                <input
                                    type="email"
                                    id="reg-email"
                                    placeholder="Enter your email"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    required
                                />
                            </div>

                            <div className="customer-form-group">
                                <label htmlFor="reg-password">Password:</label>
                                <div className="customer-password-field">
                                    <input
                                        type={showRegisterPassword ? 'text' : 'password'}
                                        id="reg-password"
                                        placeholder="Enter your password"
                                        value={password}
                                        onChange={(e) => setPassword(e.target.value)}
                                        required
                                    />
                                    <button
                                        type="button"
                                        className="customer-password-toggle-btn"
                                        onClick={() => togglePasswordVisibility(setShowRegisterPassword)}
                                        aria-label={showRegisterPassword ? 'Hide password' : 'Show password'}
                                        title={showRegisterPassword ? 'Hide password' : 'Show password'}
                                    >
                                        <span className="material-symbols-outlined" aria-hidden="true">
                                            {showRegisterPassword ? 'visibility' : 'visibility_off'}
                                        </span>
                                    </button>
                                </div>
                            </div>

                            <div className="customer-form-group">
                                <label htmlFor="confirm-password">Confirm Password:</label>
                                <div className="customer-password-field">
                                    <input
                                        type={showConfirmPassword ? 'text' : 'password'}
                                        id="confirm-password"
                                        placeholder="Confirm your password"
                                        value={confirmPassword}
                                        onChange={(e) => setConfirmPassword(e.target.value)}
                                        required
                                    />
                                    <button
                                        type="button"
                                        className="customer-password-toggle-btn"
                                        onClick={() => togglePasswordVisibility(setShowConfirmPassword)}
                                        aria-label={showConfirmPassword ? 'Hide password' : 'Show password'}
                                        title={showConfirmPassword ? 'Hide password' : 'Show password'}
                                    >
                                        <span className="material-symbols-outlined" aria-hidden="true">
                                            {showConfirmPassword ? 'visibility' : 'visibility_off'}
                                        </span>
                                    </button>
                                </div>
                            </div>

                            <button type="submit" className="customer-login-btn">REGISTER</button>

                            <p className="customer-switch-text">
                                Already have an account?{' '}
                                <button
                                    type="button"
                                    className="customer-switch-btn"
                                    onClick={() => { setIsRegistering(false); setError(''); }}
                                >
                                    Log in
                                </button>
                            </p>
                        </form>
                    )}
                </div>
            </div>
        </div>
    );
}

export default CustomerLogin;
