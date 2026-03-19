import React, { useState } from 'react';
import './PaymentScreen.css';

const CARD_ICONS = [
  { key: 'visa',  label: 'VISA',  className: 'payment-card-icon--visa' },
  { key: 'mc',    label: null,    className: 'payment-card-icon--mc' },
  { key: 'amex',  label: 'AMEX',  className: 'payment-card-icon--amex' },
];

function MastercardIcon() {
  return (
    <div className="payment-mc-circles">
      <div className="payment-mc-circles-left" />
      <div className="payment-mc-circles-right" />
    </div>
  );
}

export default function PaymentScreen({
  total = 76.50,
  itemCount = 7,
  tableNumber = 1,
}) {
  const subtotal      = parseFloat((total / 1.125).toFixed(2));
  const serviceCharge = parseFloat((total - subtotal).toFixed(2));

  const [fields, setFields] = useState({ name: '', number: '', expiry: '', cvc: '' });
  const [focused, setFocused] = useState(null);

  const handleChange = (field) => (e) => {
    setFields(prev => ({ ...prev, [field]: e.target.value }));
  };

  return (
    <div className="payment-screen">
      <header className="payment-header">
        <div className="payment-header-eyebrow">
          <span className="payment-header-rule" />
          SECURE
          <span className="payment-header-rule" />
        </div>
        <h1 className="payment-header-title">PAYMENT</h1>
      </header>

      {/* Order summary banner */}
      <div className="payment-summary">
        <div className="payment-summary-label">Order Summary</div>
        <div className="payment-summary-row">
          <span>{itemCount} items • Table {tableNumber}</span>
        </div>
        <div className="payment-summary-row">
          <span>Subtotal</span>
          <span>£{subtotal.toFixed(2)}</span>
        </div>
        <div className="payment-summary-row">
          <span>Service charge (12.5%)</span>
          <span>£{serviceCharge.toFixed(2)}</span>
        </div>
        <div className="payment-summary-row payment-summary-row--total">
          <span>Total Due</span>
          <span>£{total.toFixed(2)}</span>
        </div>
      </div>

      {/* Stripe card */}
      <div className="payment-stripe-card">
        <div className="payment-stripe-badge">
          <span className="payment-stripe-badge-logo">stripe</span>
          <span className="payment-stripe-badge-text">Secured by Stripe Payments</span>
        </div>

        <div className="payment-card-icons">
          {CARD_ICONS.map(icon => (
            <div key={icon.key} className={`payment-card-icon ${icon.className}`}>
              {icon.key === 'mc' ? <MastercardIcon /> : icon.label}
            </div>
          ))}
        </div>

        <div className="payment-field-group">
          <label className="payment-field-label" htmlFor="ps-name">Cardholder Name</label>
          <input
            id="ps-name"
            className={`payment-field-input ${focused === 'name' ? 'payment-field-input--focused' : ''}`}
            type="text"
            placeholder="James Anderson"
            value={fields.name}
            onChange={handleChange('name')}
            onFocus={() => setFocused('name')}
            onBlur={() => setFocused(null)}
            autoComplete="cc-name"
          />
        </div>

        <div className="payment-field-group">
          <label className="payment-field-label" htmlFor="ps-number">Card Number</label>
          <input
            id="ps-number"
            className={`payment-field-input payment-field-input--mono ${focused === 'number' ? 'payment-field-input--focused' : ''}`}
            type="text"
            inputMode="numeric"
            placeholder="0000  0000  0000  0000"
            value={fields.number}
            onChange={handleChange('number')}
            onFocus={() => setFocused('number')}
            onBlur={() => setFocused(null)}
            autoComplete="cc-number"
          />
        </div>

        <div className="payment-field-row">
          <div className="payment-field-group">
            <label className="payment-field-label" htmlFor="ps-expiry">Expiry Date</label>
            <input
              id="ps-expiry"
              className={`payment-field-input payment-field-input--mono ${focused === 'expiry' ? 'payment-field-input--focused' : ''}`}
              type="text"
              inputMode="numeric"
              placeholder="MM / YY"
              value={fields.expiry}
              onChange={handleChange('expiry')}
              onFocus={() => setFocused('expiry')}
              onBlur={() => setFocused(null)}
              autoComplete="cc-exp"
            />
          </div>
          <div className="payment-field-group">
            <label className="payment-field-label" htmlFor="ps-cvc">CVC</label>
            <input
              id="ps-cvc"
              className={`payment-field-input payment-field-input--mono ${focused === 'cvc' ? 'payment-field-input--focused' : ''}`}
              type="text"
              inputMode="numeric"
              placeholder="• • •"
              value={fields.cvc}
              onChange={handleChange('cvc')}
              onFocus={() => setFocused('cvc')}
              onBlur={() => setFocused(null)}
              autoComplete="cc-csc"
            />
          </div>
        </div>

        <div className="payment-divider" />

        <div className="payment-secure-note">
          <span className="payment-secure-note-icon">🔒</span>
          Your payment info is encrypted and never stored on our servers.
        </div>
      </div>

      <button className="payment-confirm-btn payment-confirm-btn--ready">
        Confirm Payment – £{total.toFixed(2)}
      </button>

      <p className="payment-back-link">← Back to orders</p>
    </div>
  );
}
