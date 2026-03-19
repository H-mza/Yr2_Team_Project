import React from 'react';

const allOrders = [
  {
    id: 1,
    paid: true,
    paidAt: '19:10',
    items: [
      { name: 'Margherita',   emoji: '🍕', kcal: 550, allergens: 'dairy, gluten', qty: 1, unitPrice: 12 },
      { name: 'Diet Coke',    emoji: '',   kcal:   1, allergens: null,             qty: 2, unitPrice:  3 },
    ],
  },
  {
    id: 2,
    paid: true,
    paidAt: '19:28',
    items: [
      { name: 'Loaded Fries', emoji: '🍕', kcal: 500, allergens: 'dairy',         qty: 2, unitPrice:  7 },
    ],
  },
  {
    id: 3,
    paid: false,
    items: [
      { name: 'Pepperoni',    emoji: '🍖', kcal: 620, allergens: 'dairy, gluten', qty: 1, unitPrice: 12 },
      { name: 'BBQ Chicken',  emoji: '🍖', kcal: 680, allergens: 'dairy, gluten', qty: 2, unitPrice: 12 },
    ],
  },
  {
    id: 4,
    paid: false,
    items: [
      { name: 'Garlic Bread',    emoji: '🍕', kcal: 320, allergens: 'gluten', qty: 1, unitPrice:  5 },
      { name: 'Sparkling Water', emoji: '',   kcal:   0, allergens: null,     qty: 3, unitPrice:  3 },
    ],
  },
];

function OrderItem({ item }) {
  return (
    <div className="order-summary-item">
      <div className="order-summary-item-info">
        <span className="order-summary-item-name">{item.name} {item.emoji}</span>
        <span className="order-summary-item-meta">
          {item.kcal} kcal{item.allergens ? ` • contains: ${item.allergens}` : ''}
        </span>
      </div>
      <div className="order-summary-item-right">
        <span className="order-summary-item-qty">{item.qty}</span>
        <span className="order-summary-item-price">£{(item.qty * item.unitPrice).toFixed(2)}</span>
      </div>
    </div>
  );
}

export default function OrderSummary({ tableNumber = 1 }) {
  const pastOrders   = allOrders.filter(o => o.paid);
  const unpaidOrders = allOrders.filter(o => !o.paid);

  let counter = 0;
  const pastLabels   = pastOrders.map(() => `Order ${++counter}`);
  const unpaidLabels = unpaidOrders.map(() => `Order ${++counter}`);

  return (
    <div className="order-summary-screen">
      <header className="order-summary-header">
        <div className="order-summary-header-eyebrow">
          <span className="order-summary-header-rule" />
          YOUR
          <span className="order-summary-header-rule" />
        </div>
        <h1 className="order-summary-header-title">ORDERS</h1>
      </header>

      <div className="order-summary-table-tag">
        <span className="order-summary-table-tag-label">Table</span>
        <strong className="order-summary-table-tag-value">{tableNumber}</strong>
      </div>

      {/* Past orders — static, always expanded for now */}
      {pastOrders.length > 0 && (
        <section className="order-summary-section">
          <div className="order-summary-section-heading">
            <span className="order-summary-section-heading-line" />
            <span className="order-summary-section-heading-text">Past Orders</span>
            <span className="order-summary-section-heading-line" />
          </div>
          {pastOrders.map((order, i) => (
            <div key={order.id} className="order-summary-past-batch">
              <div className="order-summary-card order-summary-card--past">
                <p style={{ margin: '0 0 8px', opacity: 0.7, fontSize: '0.8rem' }}>
                  {pastLabels[i]} · Paid at {order.paidAt}
                </p>
                {order.items.map((item, j) => <OrderItem key={j} item={item} />)}
              </div>
            </div>
          ))}
        </section>
      )}

      {/* Current unpaid orders — static, no selection yet */}
      {unpaidOrders.length > 0 && (
        <section className="order-summary-section">
          <div className="order-summary-section-heading">
            <span className="order-summary-section-heading-line" />
            <span className="order-summary-section-heading-text">Current Orders</span>
            <span className="order-summary-section-heading-line" />
          </div>
          {unpaidOrders.map((order, i) => (
            <div key={order.id} className="order-summary-card">
              <p style={{ margin: '0 0 8px', fontWeight: 600, fontSize: '0.9rem' }}>
                {unpaidLabels[i]}
              </p>
              {order.items.map((item, j) => <OrderItem key={j} item={item} />)}
            </div>
          ))}
        </section>
      )}

      <button className="order-summary-pay-btn">
        Pay Now
      </button>
    </div>
  );
}
