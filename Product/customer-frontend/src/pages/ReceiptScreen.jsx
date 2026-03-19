import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import './ReceiptScreen.css';

const sampleReceiptData = {
  ref: 'RCP-20483',
  table: 1,
  date: '18 Mar 2026',
  time: '19:42',
  items: [
    { name: 'Margherita',   emoji: '🍕', qty: 1, total: 12 },
    { name: 'Loaded Fries', emoji: '🍕', qty: 2, total: 14 },
    { name: 'Diet Coke',    emoji: '',   qty: 2, total:  6 },
    { name: 'Pepperoni',    emoji: '🍖', qty: 1, total: 12 },
    { name: 'BBQ Chicken',  emoji: '🍖', qty: 2, total: 24 },
  ],
  subtotal: 68.00,
  serviceCharge: 8.50,
  total: 76.50,
  cardBrand: 'VISA',
  cardLast4: '4242',
};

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

export default function ReceiptScreen({ data = sampleReceiptData, onDone }) {
  const navigate = useNavigate();
  const location = useLocation();

  // Merge router state over sample data where available
  const receiptData = location.state?.total ? {
    ...sampleReceiptData,
    table:         location.state?.tableNumber || sampleReceiptData.table,
    total:         location.state?.total,
    subtotal:      parseFloat((location.state.total / 1.125).toFixed(2)),
    serviceCharge: parseFloat((location.state.total - (location.state.total / 1.125)).toFixed(2)),
  } : data;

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
