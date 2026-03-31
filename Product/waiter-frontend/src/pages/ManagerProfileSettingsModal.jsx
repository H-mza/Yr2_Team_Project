import React, { useEffect, useState } from 'react';
import './ManagerDashboard.css';

/**
 * Modal to edit the logged-in manager's display name (PATCH /user/{id}/profile).
 */
function ManagerProfileSettingsModal({
    isOpen,
    onClose,
    apiBaseUrl,
    userId,
    initialName,
    initialEmail,
    onSaved,
}) {
    const [name, setName] = useState(initialName || '');
    const [error, setError] = useState('');
    const [isSaving, setIsSaving] = useState(false);

    useEffect(() => {
        if (isOpen) {
            setName(initialName || '');
            setError('');
        }
    }, [isOpen, initialName]);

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
                        <h2 className="manager-account-modal-title">Profile settings</h2>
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
                            Account id missing. Log out and sign in again to update your profile.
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
        const token = sessionStorage.getItem('managerToken');
        if (!token || userId == null) {
            setError('Session expired. Please log in again.');
            return;
        }
        setIsSaving(true);
        try {
            const response = await fetch(`${apiBaseUrl}/user/${userId}/profile`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({ name: name.trim() }),
            });
            if (response.status === 401 || response.status === 403) {
                setError('Not authorized.');
                return;
            }
            if (!response.ok) {
                const text = await response.text().catch(() => '');
                setError(text || 'Could not update profile.');
                return;
            }
            const data = await response.json();
            const newName = data?.name || name.trim();
            if (onSaved) onSaved(newName);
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
                    <h2 className="manager-account-modal-title">Profile settings</h2>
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
                        Update your display name. Email is tied to your login and cannot be changed here.
                    </p>
                    <div className="manager-account-form-group">
                        <label htmlFor="profileEmail">Email</label>
                        <input
                            id="profileEmail"
                            type="email"
                            value={initialEmail || ''}
                            readOnly
                            disabled
                            className="manager-profile-readonly-input"
                        />
                    </div>
                    <div className="manager-account-form-group">
                        <label htmlFor="profileName">Display name</label>
                        <input
                            id="profileName"
                            type="text"
                            value={name}
                            onChange={(ev) => setName(ev.target.value)}
                            required
                            minLength={2}
                            maxLength={100}
                        />
                    </div>
                    {error ? <p className="manager-account-modal-error">{error}</p> : null}
                    <div className="manager-account-modal-actions">
                        <button type="submit" className="manager-account-btn-primary" disabled={isSaving}>
                            {isSaving ? 'Saving…' : 'Save'}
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

export default ManagerProfileSettingsModal;
