import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { getAuthToken } from '../services/loginService';
import { getOrders } from '../services/orderService';
import { promptAlert } from '../services/alertService';
import './OrderSummary.css';

function mapOrderDto(order) {
  const items = (order.items || []).map((item) => {
    const menuItem = item.menuItem || {};
    const allergens = (menuItem.allergens || []).map((a) => a.name?.toLowerCase()).filter(Boolean).join(', ');

    return {
      name: menuItem.name || 'Menu item',
      emoji: '',
      kcal: Number(menuItem.calories || 0),
      allergens: allergens || null,
      qty: Number(item.quanity ?? item.quantity ?? 0),
      unitPrice: Number(item.unitPrice || 0) / 100,
    };
  });

  const created = order.creationTime ? new Date(order.creationTime) : new Date();
  const paid = order.paidFor;

  return {
    id: order.id,
    paid,
    paidAt: created.toLocaleString([], { hour: '2-digit', minute: '2-digit' }),
    tableNumber: Number(order.tableNumber || 0),
    customerEmail: order.customer?.email || '',
    status: order.status,
    note: order.note || '',
    items
  };
}

/* Single item row */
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

/* Collapsible past order */
function PastOrderBatch({ order, label }) {
  const [expanded, setExpanded] = useState(false);
  const subtotal = order.items.reduce((s, i) => s + i.qty * i.unitPrice, 0);

  return (
    <div className="order-summary-past-batch">
      <button
        className="order-summary-past-toggle"
        onClick={() => setExpanded(v => !v)}
        aria-expanded={expanded}
      >
        <div className="order-summary-past-toggle-left">
          <span className="order-summary-past-toggle-label">{label}</span>
        </div>
        <div className="order-summary-past-toggle-right">
          <span className={`waiter-status-badge ${getStatusClass(order.status)}`}>
            {getStatusText(order.status)}
          </span>
          <span className="order-summary-past-toggle-amount">£{subtotal.toFixed(2)}</span>
          <span className={`order-summary-chevron ${expanded ? 'order-summary-chevron--open' : ''}`}>▾</span>
        </div>
      </button>

      {expanded && (
        <div className="order-summary-card order-summary-card--past">
          {order.note && <div className="order-summary-order-note">Note: {order.note}</div>}
          {order.items.map((item, i) => <OrderItem key={i} item={item} />)}
        </div>
      )}
    </div>
  );
}

const getStatusClass = (status) => {
  switch (status) {
    case 'ORDERED': return 'waiter-status-new';
    case 'PREPARING': return 'waiter-status-preparing';
    case 'READY': return 'waiter-status-ready';
    case 'DELIVERED': return 'waiter-status-delivered';
    case 'COMPLETE': return 'waiter-status-completed';
    case 'CANCELLED': return 'waiter-status-cancelled';
    default: return '';
  }
};

const getStatusText = (status) => {
  switch (status) {
    case 'ORDERED': return 'Ordered';
    case 'PREPARING': return 'Preparing';
    case 'READY': return 'Ready';
    case 'DELIVERED': return 'Delivered';
    case 'COMPLETE': return 'Completed';
    case 'CANCELLED': return 'Cancelled';
    default: return status;
  }
};

/* Selectable unpaid order */
function UnpaidOrderBatch({ order, label, selected, onToggle }) {
  const subtotal = order.items.reduce((s, i) => s + i.qty * i.unitPrice, 0);

  return (
    <div
      className={`order-summary-unpaid-batch ${selected ? 'order-summary-unpaid-batch--selected' : ''}`}
      onClick={onToggle}
      role="checkbox"
      aria-checked={selected}
      tabIndex={0}
      onKeyDown={e => (e.key === ' ' || e.key === 'Enter') && onToggle()}
    >
      <div className="order-summary-unpaid-header">
        <div className="order-summary-unpaid-header-left">
          <div className={`order-summary-checkbox ${selected ? 'order-summary-checkbox--checked' : ''}`}>
            {selected && (
              <svg viewBox="0 0 12 10" fill="none" stroke="currentColor" strokeWidth="2.2"
                strokeLinecap="round" strokeLinejoin="round">
                <polyline points="1 5 4.5 8.5 11 1" />
              </svg>
            )}
          </div>
          <span className="order-summary-unpaid-header-label">{label}</span>
        </div>
        <span className={`waiter-status-badge ${getStatusClass(order.status)}`}>
          {getStatusText(order.status)}
        </span>
        <span className="order-summary-unpaid-header-subtotal">£{subtotal.toFixed(2)}</span>
      </div>

      <div className="order-summary-card">
        {order.note && <div className="order-summary-order-note">Note: {order.note}</div>}
        {order.items.map((item, i) => <OrderItem key={i} item={item} />)}
      </div>
    </div>
  );
}

/* Main screen */
export default function OrderSummary({ tableNumber = 1, onPayNow }) {
  const navigate = useNavigate();
  const location = useLocation();

  const table = location.state?.tableNumber || tableNumber;
  const [allOrders, setAllOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const token = getAuthToken();
    const customerId = sessionStorage.getItem('userId');
    if (!token) {
      setError('Please log in to view your orders.');
      setLoading(false);
      return;
    }

    const loadOrders = async () => {
      try {
        setError('');
        const data = await getOrders(token, customerId);
        setAllOrders(data.map(mapOrderDto));
      } catch (err) {
        setError(err.message || 'Failed to load orders.');
      } finally {
        setLoading(false);
      }
    };

    loadOrders();
  }, [table]);

  const pastOrders = useMemo(
    () => allOrders.filter((o) => o.paid || o.status == 'COMPLETE'),
    [allOrders]
  );
  const unpaidOrders = useMemo(
    () => allOrders.filter((o) => !o.paid && o.status !== 'CANCELLED' && o.status !== 'COMPLETE'),
    [allOrders]
  );
  const cancellledOrders = useMemo(
    () => allOrders.filter((o) => !o.paid && o.status == 'CANCELLED'),
    [allOrders]
  );

  const [selectedIds, setSelectedIds] = useState(new Set());

  useEffect(() => {
    setSelectedIds(new Set(unpaidOrders.map((o) => o.id)));
  }, [unpaidOrders]);

  const toggleOrder = (id) => {
    setSelectedIds(prev => {
      const next = new Set(prev);
      next.has(id) ? next.delete(id) : next.add(id);
      return next;
    });
  };

  const navigateMenu = () => {
    navigate('/menu', {});
  }
  const navigateLogout = () => {
    navigate('/customer-login');
  }

  const topbarPromptAlert = () => {
    promptAlert((e) => {
      alert(e);
    });
  }

  const renderTopbar = () => (
    <div className="topbar">
      <button onClick={() => navigate('/menu')}>Back</button>
      <button onClick={topbarPromptAlert}>Request assistance</button>
      <button onClick={navigateMenu}>Menu</button>
      <button onClick={navigateLogout}>Log out</button>
    </div>
  );

  const selectedOrders = unpaidOrders.filter(o => selectedIds.has(o.id));
  const selectedSubtotal = selectedOrders.flatMap(o => o.items).reduce((s, i) => s + i.qty * i.unitPrice, 0);
  const total = parseFloat(selectedSubtotal.toFixed(2));
  const noneSelected = selectedIds.size === 0;

  let counter = 0;
  const pastLabels = pastOrders.map(() => `Order ${++counter}`);
  const unpaidLabels = unpaidOrders.map(() => `Order ${++counter}`);
  const cancelledLabels = cancellledOrders.map(() => `Order ${++counter}`);

  return (
    <div className="order-summary-page">
      {
        loading ? (
          <div className="order-summary-screen">
              {renderTopbar()}
            <div className="order-summary-totals-card">
              <p className="order-summary-totals-none">Loading orders...</p>
            </div>
          </div>
        )
          :
          error ? (
            <div className="order-summary-screen">
                {renderTopbar()}
              <div className="order-summary-totals-card">
                <button
                  className="order-summary-totals-none"
                  onClick={navigateLogout}
                >{error}
                </button>
              </div>
            </div>
          )
            :
            (
              <div className="order-summary-screen">
                {renderTopbar()}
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
                  <strong className="order-summary-table-tag-value">
                    {
                      unpaidOrders.find(
                        order => selectedIds.has(order.id)
                      )?.tableNumber || (
                        unpaidOrders.length > 0
                          ? unpaidOrders[0].tableNumber
                          : table
                      )
                    }
                  </strong>
                </div>

                {unpaidOrders.length > 0 && (
                  <section className="order-summary-section">
                    <div className="order-summary-section-heading">
                      <span className="order-summary-section-heading-line" />
                      <span className="order-summary-section-heading-text">Current Orders</span>
                      <span className="order-summary-section-heading-line" />
                    </div>
                    <p className="order-summary-hint">Tap an order to select it for payment</p>

                    {unpaidOrders.map((order, i) => (
                      <UnpaidOrderBatch
                        key={order.id}
                        order={order}
                        label={unpaidLabels[i]}
                        selected={selectedIds.has(order.id)}
                        onToggle={() => toggleOrder(order.id)}
                      />
                    ))}
                  </section>
                )}

                {pastOrders.length > 0 && (
                  <section className="order-summary-section">
                    <div className="order-summary-section-heading">
                      <span className="order-summary-section-heading-line" />
                      <span className="order-summary-section-heading-text">Paid Orders</span>
                      <span className="order-summary-section-heading-line" />
                    </div>
                    {pastOrders.map((order, i) => (
                      <PastOrderBatch key={order.id} order={order} label={pastLabels[i]} />
                    ))}
                  </section>
                )}

                {cancellledOrders.length > 0 && (
                  <section className="order-summary-section">
                    <div className="order-summary-section-heading">
                      <span className="order-summary-section-heading-line" />
                      <span className="order-summary-section-heading-text">Cancelled Orders</span>
                      <span className="order-summary-section-heading-line" />
                    </div>
                    {cancellledOrders.map((order, i) => (
                      <PastOrderBatch key={order.id} order={order} label={cancelledLabels[i]} />
                    ))}
                  </section>
                )}

                <div className="order-summary-pay-frame">
                  <div className={`order-summary-totals-card ${noneSelected ? 'order-summary-totals-card--empty' : ''}`}>
                    {noneSelected ? (
                      <p className="order-summary-totals-none">No orders selected</p>
                    ) : (
                      <>
                        {selectedOrders.map((order) => {
                          const sub = order.items.reduce((s, it) => s + it.qty * it.unitPrice, 0);
                          const idx = unpaidOrders.indexOf(order);
                          return (
                            <div className="order-summary-totals-row" key={order.id}>
                              <span>{unpaidLabels[idx]}</span>
                              <span>£{sub.toFixed(2)}</span>
                            </div>
                          );
                        })}
                        <div className="order-summary-totals-row order-summary-totals-row--grand">
                          <span>Total</span>
                          <span>£{total.toFixed(2)}</span>
                        </div>
                      </>
                    )}
                  </div>
                  <button
                    className="order-summary-pay-btn"
                    disabled={noneSelected}
                    onClick={() => !noneSelected && navigate('/payment', {
                      state: {
                        total,
                        selectedIds: Array.from(selectedIds),
                        tableNumber: table,
                        selectedOrders: selectedOrders.map((order) => ({
                          id: order.id,
                          amount: Number(order.items.reduce((sum, item) => sum + item.qty * item.unitPrice, 0).toFixed(2)),
                          items: order.items.map((item) => ({
                            name: item.name,
                            qty: item.qty,
                            unitPrice: item.unitPrice,
                            total: Number((item.qty * item.unitPrice).toFixed(2))
                          }))
                        }))
                      }
                    })}
                  >
                    {noneSelected ? 'Select orders to pay' : `Pay Now — £${total.toFixed(2)}`}
                  </button>
                </div>
              </div>
            )
      }
    </div>
  );
}
