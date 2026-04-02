import React, { useEffect, useState } from 'react';
import { updateCustomerProfile } from '../services/customerProfileService';
import './Menu.css';

function CustomerProfileSettingsModal({
  isOpen,
  onClose,
  userId,
  initialName,
  initialEmail,
  onSaved,
  onChangePassword,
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
      <div className="customer-profile-modal-overlay customer-profile-sub-overlay" onClick={onClose}>
        <div className="customer-profile-modal-container" onClick={(event) => event.stopPropagation()}>
          <header className="customer-profile-modal-header">
            <h2 className="customer-profile-modal-title">Profile settings</h2>
            <button
              type="button"
              className="customer-profile-modal-close-btn"
              onClick={onClose}
              aria-label="Close"
            >
              ×
            </button>
          </header>
          <div className="customer-profile-modal-form">
            <p className="customer-profile-modal-error">
              Account id missing. Log out and sign in again to update your profile.
            </p>
            <div className="customer-profile-modal-actions customer-profile-modal-actions--stacked">
              <button type="button" className="customer-profile-btn-secondary" onClick={onClose}>
                OK
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');

    const token = sessionStorage.getItem('token');
    if (!token || userId == null) {
      setError('Session expired. Please log in again.');
      return;
    }

    setIsSaving(true);
    try {
      const data = await updateCustomerProfile(userId, name, token);
      const newName = data?.name || name.trim();
      if (onSaved) onSaved(newName);
      onClose();
    } catch (err) {
      setError(err.message || 'Could not update profile.');
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <div className="customer-profile-modal-overlay customer-profile-sub-overlay" onClick={onClose}>
      <div className="customer-profile-modal-container" onClick={(event) => event.stopPropagation()}>
        <header className="customer-profile-modal-header">
          <h2 className="customer-profile-modal-title">Profile settings</h2>
          <button
            type="button"
            className="customer-profile-modal-close-btn"
            onClick={onClose}
            aria-label="Close"
          >
            ×
          </button>
        </header>
        <form className="customer-profile-modal-form" onSubmit={handleSubmit}>
          <p className="customer-profile-settings-hint">
            Update your display name. Email is tied to your login and cannot be changed here.
          </p>
          <div className="customer-profile-form-group">
            <label htmlFor="profileEmail">Email</label>
            <input
              id="profileEmail"
              type="email"
              value={initialEmail || ''}
              readOnly
              disabled
              className="customer-profile-readonly-input"
            />
          </div>
          <div className="customer-profile-form-group">
            <label htmlFor="profileName">Display name</label>
            <input
              id="profileName"
              type="text"
              value={name}
              onChange={(event) => setName(event.target.value)}
              required
              minLength={2}
              maxLength={100}
            />
          </div>
          <button
            type="button"
            className="customer-profile-btn-secondary customer-profile-btn-secondary--full"
            onClick={onChangePassword}
          >
            Change password
          </button>
          {error ? <p className="customer-profile-modal-error">{error}</p> : null}
          <div className="customer-profile-modal-actions">
            <button type="submit" className="customer-profile-btn-primary" disabled={isSaving}>
              {isSaving ? 'Saving…' : 'Save'}
            </button>
            <button type="button" className="customer-profile-btn-secondary" onClick={onClose}>
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default CustomerProfileSettingsModal;
