import React from 'react';
import './ProfileModal.css';

function ProfileModal({ isOpen, onClose, user, onProfileSettings, onChangePassword, onLogout }) {
    if (!isOpen) return null;

    const handleProfileSettings = () => {
        if (onProfileSettings) onProfileSettings();
        else console.log('Navigate to Profile Settings');
    };

    const handleChangePassword = () => {
        if (onChangePassword) onChangePassword();
        else console.log('Navigate to Change Password');
    };

    const handleLogout = () => {
        if (onLogout) {
            onLogout();
        } else {
            if (window.confirm('Are you sure you want to logout?')) {
                console.log('Logging out...');
                onClose();
            }
        }
    };

    const name = user?.name || 'Waiters Name';
    const role = user?.role || 'Waiter Account';
    const avatarUrl = user?.avatarUrl || null;

    return (
        <div className="profile-modal-overlay" onClick={onClose}>
            <div className="profile-modal-container" onClick={(e) => e.stopPropagation()}>

                <header className="profile-modal-header">
                    <h2 className="profile-modal-title">Profile</h2>
                    <button className="profile-modal-close-btn" onClick={onClose}>×</button>
                </header>

                <div className="profile-section">
                    <div className="profile-avatar">
                        {avatarUrl ? (
                            <img src={avatarUrl} alt={name} />
                        ) : (
                            <span className="profile-avatar-placeholder">👤</span>
                        )}
                    </div>
                    <h2 className="profile-name">{name}</h2>
                    <p className="profile-role">{role}</p>
                </div>

                <nav className="profile-menu">
                    <button className="profile-menu-item" onClick={handleProfileSettings}>
                        <span className="profile-menu-item-icon">⚙️</span>
                        <span className="profile-menu-item-label">Profile Settings</span>
                        <span className="profile-menu-item-arrow">›</span>
                    </button>

                    <button className="profile-menu-item" onClick={handleChangePassword}>
                        <span className="profile-menu-item-icon">🔑</span>
                        <span className="profile-menu-item-label">Change Password</span>
                        <span className="profile-menu-item-arrow">›</span>
                    </button>

                    <button className="profile-menu-item logout-item" onClick={handleLogout}>
                        <span className="profile-menu-item-icon">🚪</span>
                        <span className="profile-menu-item-label">Logout</span>
                    </button>
                </nav>

            </div>
        </div>
    );
}

export default ProfileModal;
