import React, { useState } from 'react';
import './EditOrderModal.css';

// Edit Order Modal component
function EditOrderModal({ isOpen, onClose, order }) {
    const [status, setStatus] = useState(order?.status || 'preparing');
    const [customerNotes, setCustomerNotes] = useState(order?.notes || '');
    const [orderItems, setOrderItems] = useState(order?.items || []);

    if (!isOpen) return null;

    const handleQuantityChange = (itemId, change) => {
        setOrderItems(items => 
            items.map(item => {
                if (item.id === itemId) {
                    const newQty = Math.max(0, item.quantity + change);
                    return { ...item, quantity: newQty };
                }
                return item;
            })
        );
    };

    const handleRemoveItem = (itemId) => {
        setOrderItems(items => items.filter(item => item.id !== itemId));
    };

    const handleSaveChanges = () => {
        // TODO: Save order changes via API
        console.log('Saving changes:', { status, customerNotes, orderItems });
        onClose();
    };

    const handleCancelOrder = () => {
        // TODO: Cancel order via API
        if (window.confirm('Are you sure you want to cancel this order?')) {
            console.log('Canceling order:', order?.id);
            onClose();
        }
    };

    const handleMarkDelivered = () => {
        // TODO: Mark order as delivered via API
        console.log('Marking order as delivered:', order?.id);
        onClose();
    };

    const formatPrice = (price) => {
        return `£${Number(price).toFixed(2)}`;
    };

    const formatTime = (date) => {
        if (!date) return '(Live Time)';
        return new Date(date).toLocaleTimeString('en-GB', { 
            hour: '2-digit', 
            minute: '2-digit' 
        });
    };

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div className="modal-container" onClick={(e) => e.stopPropagation()}>
                <header className="modal-header">
                    <span className="notification-icon">🔔</span>
                    <h2>Edit Order</h2>
                    <button className="close-btn" onClick={onClose}>×</button>
                </header>

                <div className="modal-body">
                    <div className="order-info">
                        <div className="order-info-left">
                            <span className="order-table">
                                Table #{order?.table || '(no.)'} - Order ID: [{order?.id || 'xxxx'}]
                            </span>
                        </div>
                        <div className="order-info-right">
                            <span className="order-time">{formatTime(new Date())}</span>
                            <span className="order-timestamp">
                                Time Ordered: {formatTime(order?.timeOrdered)}
                            </span>
                        </div>
                    </div>

                    <div className="form-section">
                        <div className="form-group">
                            <label htmlFor="order-status">Status:</label>
                            <select 
                                id="order-status" 
                                name="status"
                                value={status}
                                onChange={(e) => setStatus(e.target.value)}
                            >
                                <option value="new">New</option>
                                <option value="preparing">Preparing</option>
                                <option value="ready">Ready</option>
                                <option value="delivered">Delivered</option>
                            </select>
                        </div>

                        <div className="form-group">
                            <label htmlFor="customer-notes">Customer Notes:</label>
                            <textarea 
                                id="customer-notes" 
                                name="notes" 
                                rows="3"
                                value={customerNotes}
                                onChange={(e) => setCustomerNotes(e.target.value)}
                                placeholder="Add customer notes here..."
                            ></textarea>
                        </div>
                    </div>

                    <div className="order-items-section">
                        <h3>Order Items</h3>
                        
                        <table className="items-table">
                            <thead>
                                <tr>
                                    <th>ITEM</th>
                                    <th>PRICE</th>
                                    <th>QTY</th>
                                    <th>ACTIONS</th>
                                </tr>
                            </thead>
                            <tbody>
                                {orderItems.length > 0 ? (
                                    orderItems.map((item) => (
                                        <tr key={item.id}>
                                            <td>{item.name || '(Item)'}</td>
                                            <td>{formatPrice(item.price || 0)}</td>
                                            <td>
                                                <div className="quantity-control">
                                                    <button 
                                                        className="qty-btn qty-minus"
                                                        onClick={() => handleQuantityChange(item.id, -1)}
                                                    >
                                                        -
                                                    </button>
                                                    <span className="qty-display">x{item.quantity || 0}</span>
                                                    <button 
                                                        className="qty-btn qty-plus"
                                                        onClick={() => handleQuantityChange(item.id, 1)}
                                                    >
                                                        +
                                                    </button>
                                                </div>
                                            </td>
                                            <td>
                                                <button 
                                                    className="btn-remove"
                                                    onClick={() => handleRemoveItem(item.id)}
                                                >
                                                    Remove
                                                </button>
                                                <button 
                                                    className="btn-delete"
                                                    onClick={() => handleRemoveItem(item.id)}
                                                >
                                                    X
                                                </button>
                                            </td>
                                        </tr>
                                    ))
                                ) : (
                                    <tr>
                                        <td colSpan="4" style={{ textAlign: 'center', padding: '20px' }}>
                                            No items in order
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>

                        <button className="btn-add-items">
                            + ADD ITEMS
                        </button>
                    </div>
                </div>

                <footer className="modal-footer">
                    <button className="btn-secondary" onClick={handleSaveChanges}>
                        Save Changes
                    </button>
                    <button className="btn-danger" onClick={handleCancelOrder}>
                        Cancel Order
                    </button>
                    <button className="btn-primary" onClick={handleMarkDelivered}>
                        Mark as Delivered
                    </button>
                    <button className="btn-secondary" onClick={onClose}>
                        Back to Dashboard
                    </button>
                </footer>
            </div>
        </div>
    );
}

export default EditOrderModal;

