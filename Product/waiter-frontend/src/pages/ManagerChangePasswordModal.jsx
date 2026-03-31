import React, { useEffect, useState } from 'react';
import './ManagerDashboard.css';

/**
 * Modal to change password for the logged-in manager (POST /user/{id}/password).
 */
function ManagerChangePasswordModal({ isOpen, onClose, apiBaseUrl, userId, onSaved }) {
    const [password, setPassword] = useState('');
    const [confirm, setConfirm] = useState('');
    const [error, setError] = useState('');
    const [isSaving, setIsSaving] = useState(false);

    useEffect(() => {
        if (isOpen) {
            setPassword('');
            setConfirm('');
            setError('');
        }
    }, [isOpen]);

    if (!isOpen) return null;

    if (userId == null) {
        return (
            <div
                className="manager-account-modal-overlay manager-profile-sub-overlay"
                onClick={onClose}
            >
                <div
                    className="manager-account-modal-container"
                    onClick={(ev) => ev.stopPropagation()}
                >
                    <header className="manager-account-modal-header">
                        <h2 className="manager-account-modal-title">Change password</h2>
                        <button
                            type="button"
                            className="manager-account-modal-close-btn"
                            onClick={onClose}
                            aria-label="Close"
                        >
                            ×
                        </button>
                    </header>
                    <div className="manager-account-modal-form">
                        <p className="manager-account-modal-error">
                            Account id missing. Log out and sign in again to change your password.
                        </p>
                        <div className="manager-account-modal-actions">
                            <button type="button" className="manager-account-btn-primary" onClick={onClose}>
                                OK
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        if (password !== confirm) {
            setError('Passwords do not match.');
            return;
        }
        const token = sessionStorage.getItem('managerToken');
        if (!token || userId == null) {
            setError('Session expired. Please log in again.');
            return;
        }
        setIsSaving(true);
        try {
            const response = await fetch(`${apiBaseUrl}/user/${userId}/password`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({ password }),
            });
            if (response.status === 401 || response.status === 403) {
                setError('Not authorized.');
                return;
            }
            if (!response.ok) {
                const text = await response.text().catch(() => '');
                setError(text || 'Could not change password.');
                return;
            }
            if (onSaved) onSaved();
            onClose();
        } catch {
            setError('Could not connect to backend.');
        } finally {
            setIsSaving(false);
        }
    };

    return (
        <div
            className="manager-account-modal-overlay manager-profile-sub-overlay"
            onClick={onClose}
        >
            <div
                className="manager-account-modal-container"
                onClick={(ev) => ev.stopPropagation()}
            >
                <header className="manager-account-modal-header">
                    <h2 className="manager-account-modal-title">Change password</h2>
                    <button
                        type="button"
                        className="manager-account-modal-close-btn"
                        onClick={onClose}
                        aria-label="Close"
                    >
                        ×
                    </button>
                </header>
                <form className="manager-account-modal-form" onSubmit={handleSubmit}>
                    <p className="manager-profile-settings-hint">
                        Use 8–72 characters with lowercase, uppercase, and a number.
                    </p>
                    <div className="manager-account-form-group">
                        <label htmlFor="newPassword">New password</label>
                        <input
                            id="newPassword"
                            type="password"
                            value={password}
                            onChange={(ev) => setPassword(ev.target.value)}
                            required
                            autoComplete="new-password"
                        />
                    </div>
                    <div className="manager-account-form-group">
                        <label htmlFor="confirmPassword">Confirm password</label>
                        <input
                            id="confirmPassword"
                            type="password"
                            value={confirm}
                            onChange={(ev) => setConfirm(ev.target.value)}
                            required
                            autoComplete="new-password"
                        />
                    </div>
                    {error ? <p className="manager-account-modal-error">{error}</p> : null}
                    <div className="manager-account-modal-actions">
                        <button type="submit" className="manager-account-btn-primary" disabled={isSaving}>
                            {isSaving ? 'Updating…' : 'Update password'}
                        </button>
                        <button
                            type="button"
                            className="manager-account-btn-secondary"
                            onClick={onClose}
                        >
                            Cancel
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default ManagerChangePasswordModal;
