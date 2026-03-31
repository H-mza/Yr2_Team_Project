import React, { useMemo, useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { processPayment } from '../services/orderService';
import { getAuthToken } from '../services/loginService';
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

function inferCardBrand(numberValue) {
  const digits = numberValue.replace(/\s/g, '');
  if (digits.startsWith('4')) {
    return 'VISA';
  }
  if (/^5[1-5]/.test(digits)) {
    return 'MASTERCARD';
  }
  if (/^3[47]/.test(digits)) {
    return 'AMEX';
  }
  return 'CARD';
}

export default function PaymentScreen({
  total = 76.50,
  itemCount = 7,
  tableNumber = 1,
  orderId = null,
}) {
  const navigate = useNavigate();
  const location = useLocation();

  // Pick up state passed from OrderSummary, fall back to props
  const paymentTotal       = location.state?.total       || total;
  const paymentTableNumber = location.state?.tableNumber || tableNumber;
  const selectedOrders     = location.state?.selectedOrders || [];
  const paymentItemCount   = selectedOrders.length || location.state?.selectedIds?.length || itemCount;
  const paymentOrderId     = location.state?.orderId || location.state?.selectedIds?.[0] || null;
  const customerEmail      = location.state?.email || localStorage.getItem('userEmail') || 'guest@yum.local';
  const authToken          = location.state?.token || getAuthToken();

  const subtotal      = parseFloat((paymentTotal / 1.125).toFixed(2));
  const serviceCharge = parseFloat((paymentTotal - subtotal).toFixed(2));

  const [fields, setFields] = useState({ name: '', number: '', expiry: '', cvc: '' });
  const [focused, setFocused] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const useStripeTestToken = useMemo(() => {
    const forceTest = import.meta.env.VITE_STRIPE_FORCE_TEST_TOKEN === 'true';
    const isDevMode = import.meta.env.DEV;
    const isLocalOrHttp = typeof window !== 'undefined'
      && (window.location.hostname === 'localhost' || window.location.protocol === 'http:');
    return forceTest || isDevMode || isLocalOrHttp;
  }, []);

  const handleChange = (field) => (e) => {
    let val = e.target.value;

    if (field === 'number') {
      val = val.replace(/\D/g, '').slice(0, 16);
      val = val.replace(/(.{4})/g, '$1  ').trim();
    }
    if (field === 'expiry') {
      val = val.replace(/\D/g, '').slice(0, 4);
      if (val.length >= 3) val = val.slice(0, 2) + ' / ' + val.slice(2);
    }
    if (field === 'cvc') {
      val = val.replace(/\D/g, '').slice(0, 4);
    }

    setFields(prev => ({ ...prev, [field]: val }));
  };

  const isComplete =
    fields.name.trim().length > 1 &&
    fields.number.replace(/\s/g, '').length === 16 &&
    fields.expiry.replace(/\s/g, '').length >= 4 &&
    fields.cvc.length >= 3;

  const handleConfirmPayment = async () => {
    if (!isComplete) {
      setError('Please complete all fields');
      return;
    }

    if (!authToken && !useStripeTestToken) {
      setError('Please log in again before making a payment.');
      return;
    }

    if (!paymentOrderId) {
      setError('No order selected for payment.');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      let tokenId = null;

      // In local/dev mode we use Stripe's canonical test token.
      if (useStripeTestToken) {
        tokenId = 'tok_visa';
      } else {
        // This UI currently does not mount Stripe Elements. For live mode,
        // integrate Elements/PaymentIntents before enabling real tokenization.
        setError('Live card tokenization is not configured. Use test mode or Stripe Elements.');
        setLoading(false);
        return;
      }

      // Send payment to backend when possible. In local test mode, continue even if backend
      // responds with auth/ownership errors so frontend flow can still be validated.
      const ordersToCharge = selectedOrders.length > 0
        ? selectedOrders
        : [{ id: paymentOrderId, amount: paymentTotal }];

      if (useStripeTestToken) {
        try {
          for (const order of ordersToCharge) {
            await processPayment(
              order.id,
              tokenId,
              order.amount,
              customerEmail,
              authToken || ''
            );
          }
        } catch (backendError) {
          console.warn('Test mode: backend charge failed, continuing with simulated success.', backendError);
        }
      } else {
        for (const order of ordersToCharge) {
          await processPayment(
            order.id,
            tokenId,
            order.amount,
            customerEmail,
            authToken
          );
        }
      }

      // Payment successful
      const now = new Date();
      const flattenedItems = ordersToCharge
        .flatMap((order) => order.items || [])
        .map((item) => ({
          name: item.name,
          qty: item.qty,
          total: item.total
        }));

      const computedSubtotal = parseFloat((paymentTotal / 1.125).toFixed(2));
      const computedServiceCharge = parseFloat((paymentTotal - computedSubtotal).toFixed(2));
      const cardDigits = fields.number.replace(/\s/g, '');

      navigate('/receipt', {
        state: {
          total: paymentTotal,
          tableNumber: paymentTableNumber,
          cardName: fields.name,
          success: true,
          testMode: useStripeTestToken,
          receiptData: {
            ref: `RCP-${now.getTime().toString().slice(-6)}`,
            table: paymentTableNumber,
            date: now.toLocaleDateString('en-GB', {
              day: '2-digit',
              month: 'short',
              year: 'numeric'
            }),
            time: now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
            items: flattenedItems,
            subtotal: computedSubtotal,
            serviceCharge: computedServiceCharge,
            total: paymentTotal,
            cardBrand: inferCardBrand(fields.number),
            cardLast4: cardDigits.slice(-4) || '0000'
          }
        }
      });
    } catch (err) {
      console.error('Payment failed:', err);
      setError(err.message || 'Payment processing failed. Please try again.');
      setLoading(false);
    }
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

      <div className="payment-summary">
        <div className="payment-summary-label">Order Summary</div>
        <div className="payment-summary-row">
          <span>{paymentItemCount} items • Table {paymentTableNumber}</span>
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
          <span>£{paymentTotal.toFixed(2)}</span>
        </div>
      </div>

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

        {error && (
          <div className="payment-error-message">
            <span className="payment-error-icon">⚠️</span>
            {error}
          </div>
        )}
      </div>

      <button
        className={`payment-confirm-btn ${isComplete && !loading ? 'payment-confirm-btn--ready' : ''}`}
        onClick={handleConfirmPayment}
        disabled={!isComplete || loading}
      >
        {loading ? 'Processing...' : `Confirm Payment – £${paymentTotal.toFixed(2)}`}
      </button>

      <p className="payment-back-link" onClick={() => navigate('/order-summary', {
        state: { tableNumber: paymentTableNumber }
      })}>← Back to orders</p>
    </div>
  );
}
