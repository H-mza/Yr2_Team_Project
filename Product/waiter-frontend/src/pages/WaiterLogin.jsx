import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './WaiterLogin.css';
import { loginWaiter } from '../services/waiterAuthService';

/**
 * Waiter login page component.
 * Handles waiter authentication and redirects to the waiter dashboard.
 *
 * @returns {JSX.Element} Waiter login page UI.
 */
function WaiterLogin() {
    const navigate = useNavigate();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    /**
     * Submit login form and authenticate waiter credentials.
     *
     * @param {React.FormEvent<HTMLFormElement>} e - Form submit event.
     * @returns {Promise<void>} Resolves after login flow completes.
     */
    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        if (!email.trim() || !password) {
            setError('Please enter your email and password.');
            return;
        }

        try {
            setIsLoading(true);
            const data = await loginWaiter(email.trim(), password);
            sessionStorage.setItem('token', data.token);
            sessionStorage.setItem('userName', data.userInfoDto?.name || 'Waiter');
            sessionStorage.setItem('userId', data.userInfoDto?.id);
            sessionStorage.setItem('userEmail', data.userInfoDto?.email || email.trim());
            sessionStorage.setItem('userRoles', JSON.stringify(data.userInfoDto?.roles || []));
            navigate('/waiter-dashboard');
        } catch (err) {
            setError(err.message);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="waiter-login-container">
            <div className="waiter-login-wrapper">
                <div className="waiter-login-box">
                <div className="waiter-logo-container">
                    <img src={`${import.meta.env.BASE_URL}yumlogo.png`} alt="YUM Logo" className="waiter-login-restaurant-logo" />
                </div>
                <h2 className="waiter-login-page-title">Waiter Login</h2>
                
                <form className="waiter-login-form" onSubmit={handleSubmit}>
                    <div className="waiter-form-group">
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
                    
                    <div className="waiter-form-group">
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

                    {error && <p className="waiter-form-message waiter-form-error">{error}</p>}
                    
                    <button type="submit" className="waiter-login-btn" disabled={isLoading}>
                        {isLoading ? 'PLEASE WAIT...' : 'LOG IN'}
                    </button>
                </form>
                </div>
            </div>
        </div>
    );
}

export default WaiterLogin;

