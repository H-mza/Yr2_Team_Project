import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import './ReceiptScreen.css';

function ReceiptItem({ item }) {
  return (
    <div className="receipt-item">
      <div className="receipt-item-left">
        <span className="receipt-item-name">{item.name} {item.emoji}</span>
        <span className="receipt-item-qty">x{item.qty}</span>
      </div>
      <span className="receipt-item-price">£{item.total.toFixed(2)}</span>
    </div>
  );
}

export default function ReceiptScreen() {
  const navigate = useNavigate();
  const location = useLocation();

  const now = new Date();
  const fallbackTotal = Number(location.state?.total || 0);
  const fallbackSubtotal = Number((fallbackTotal / 1.125).toFixed(2));
  const fallbackServiceCharge = Number((fallbackTotal - fallbackSubtotal).toFixed(2));

  const receiptData = {
    ref: `RCP-${now.getTime().toString().slice(-6)}`,
    table: location.state?.tableNumber || 1,
    date: now.toLocaleDateString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    }),
    time: now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    items: [],
    subtotal: fallbackSubtotal,
    serviceCharge: fallbackServiceCharge,
    total: fallbackTotal,
    cardBrand: 'CARD',
    cardLast4: '0000',
    ...(location.state?.receiptData || {})
  };

  return (
    <div className="receipt-screen">
      <header className="receipt-header">
        <div className="receipt-header-eyebrow">
          <span className="receipt-header-rule" />
          PAYMENT
          <span className="receipt-header-rule" />
        </div>
        <h1 className="receipt-header-title">RECEIPT</h1>
      </header>

      <div className="receipt-success">
        <div className="receipt-success-circle">
          <svg className="receipt-success-tick" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
            <polyline points="20 6 9 17 4 12" />
          </svg>
        </div>
        <p className="receipt-success-title">Payment Successful</p>
        <p className="receipt-success-sub">Thank you for dining with us!</p>
      </div>

      <div className="receipt-card">
        <div className="receipt-card-header">
          <span className="receipt-card-header-label">Receipt</span>
          <span className="receipt-card-header-ref">#{receiptData.ref}</span>
        </div>

        <div className="receipt-card-body">
          <div className="receipt-meta">
            <div className="receipt-meta-block">
              <span className="receipt-meta-label">Table</span>
              <span className="receipt-meta-value">{receiptData.table}</span>
            </div>
            <div className="receipt-meta-block">
              <span className="receipt-meta-label">Date</span>
              <span className="receipt-meta-value">{receiptData.date}</span>
            </div>
            <div className="receipt-meta-block">
              <span className="receipt-meta-label">Time</span>
              <span className="receipt-meta-value">{receiptData.time}</span>
            </div>
          </div>

          <p className="receipt-items-label">Items Ordered</p>

          <div className="receipt-items">
            {receiptData.items.length === 0 && (
              <div className="receipt-item">
                <div className="receipt-item-left">
                  <span className="receipt-item-name">Order payment</span>
                  <span className="receipt-item-qty">x1</span>
                </div>
                <span className="receipt-item-price">£{receiptData.total.toFixed(2)}</span>
              </div>
            )}
            {receiptData.items.map((item, i) => (
              <ReceiptItem key={i} item={item} />
            ))}
          </div>

          <div className="receipt-totals">
            <div className="receipt-totals-row">
              <span>Subtotal</span>
              <span>£{receiptData.subtotal.toFixed(2)}</span>
            </div>
            <div className="receipt-totals-row">
              <span>Service charge (12.5%)</span>
              <span>£{receiptData.serviceCharge.toFixed(2)}</span>
            </div>
            <div className="receipt-totals-row receipt-totals-row--grand">
              <span>Total Paid</span>
              <span>£{receiptData.total.toFixed(2)}</span>
            </div>
          </div>
        </div>
      </div>

      <div className="receipt-payment-method">
        <p className="receipt-payment-method-label">Payment Method</p>
        <div className="receipt-payment-method-row">
          <div className="receipt-payment-method-card-info">
            <span className="receipt-payment-method-brand">{receiptData.cardBrand}</span>
            <span className="receipt-payment-method-number">
              •••• •••• •••• {receiptData.cardLast4}
            </span>
          </div>
          <div className="receipt-payment-method-status">
            <span className="receipt-payment-method-dot" />
            Paid
          </div>
        </div>
      </div>

      <button className="receipt-done-btn" onClick={() => navigate('/menu')}>
        Done
      </button>
    </div>
  );
}
