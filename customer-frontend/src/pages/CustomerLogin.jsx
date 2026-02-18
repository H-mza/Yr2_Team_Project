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
                    <h2 className="customer-page-title">Customer Login</h2>
                </div>
            </div>
        </div>
    );
}

export default CustomerLogin;
