import React, { useEffect, useState } from 'react';
import { updateCustomerPassword } from '../services/customerPasswordService';
import './Menu.css';

function CustomerChangePasswordModal({ isOpen, onClose, userId, onSaved }) {
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError] = useState('');
  const [isSaving, setIsSaving] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  useEffect(() => {
    if (isOpen) {
      setPassword('');
      setConfirm('');
      setError('');
      setShowPassword(false);
      setShowConfirmPassword(false);
    }
  }, [isOpen]);

  if (!isOpen) return null;

  if (userId == null) {
    return (
      <div className="customer-profile-modal-overlay customer-profile-sub-overlay" onClick={onClose}>
        <div className="customer-profile-modal-container" onClick={(event) => event.stopPropagation()}>
          <header className="customer-profile-modal-header">
            <h2 className="customer-profile-modal-title">Change password</h2>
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
              Account id missing. Log out and sign in again to change your password.
            </p>
            <div className="customer-profile-modal-actions">
              <button type="button" className="customer-profile-btn-primary" onClick={onClose}>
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

    if (password !== confirm) {
      setError('Passwords do not match.');
      return;
    }

    const token = sessionStorage.getItem('token');
    if (!token || userId == null) {
      setError('Session expired. Please log in again.');
      return;
    }

    setIsSaving(true);
    try {
      await updateCustomerPassword(userId, password, token);
      if (onSaved) onSaved();
      onClose();
    } catch (err) {
      setError(err.message || 'Could not change password.');
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <div className="customer-profile-modal-overlay customer-profile-sub-overlay" onClick={onClose}>
      <div className="customer-profile-modal-container" onClick={(event) => event.stopPropagation()}>
        <header className="customer-profile-modal-header">
          <h2 className="customer-profile-modal-title">Change password</h2>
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
            Use 8–72 characters with lowercase, uppercase, and a number.
          </p>
          <div className="customer-profile-form-group">
            <label htmlFor="newPassword">New password</label>
            <div className="customer-password-field">
              <input
                id="newPassword"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                required
                autoComplete="new-password"
                minLength={8}
                maxLength={72}
              />
              <button
                type="button"
                className="customer-password-toggle-btn"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
                title={showPassword ? 'Hide password' : 'Show password'}
              >
                <span className="material-symbols-outlined" aria-hidden="true">
                  {showPassword ? 'visibility_off' : 'visibility'}
                </span>
              </button>
            </div>
          </div>
          <div className="customer-profile-form-group">
            <label htmlFor="confirmPassword">Confirm password</label>
            <div className="customer-password-field">
              <input
                id="confirmPassword"
                type={showConfirmPassword ? 'text' : 'password'}
                value={confirm}
                onChange={(event) => setConfirm(event.target.value)}
                required
                autoComplete="new-password"
                minLength={8}
                maxLength={72}
              />
              <button
                type="button"
                className="customer-password-toggle-btn"
                onClick={() => setShowConfirmPassword((prev) => !prev)}
                aria-label={showConfirmPassword ? 'Hide password' : 'Show password'}
                title={showConfirmPassword ? 'Hide password' : 'Show password'}
              >
                <span className="material-symbols-outlined" aria-hidden="true">
                  {showConfirmPassword ? 'visibility_off' : 'visibility'}
                </span>
              </button>
            </div>
          </div>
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

export default CustomerChangePasswordModal;
