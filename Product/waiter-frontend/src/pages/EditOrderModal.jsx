import React, { useEffect, useState } from 'react';
import './EditOrderModal.css';

// Edit Order Modal component
function EditOrderModal({ menu, categories, isOpen, onClose, order, onSave, onCancel, onMarkDelivered }) {
    const [status, setStatus] = useState('preparing');
    const [customerNote, setCustomerNote] = useState('');
    const [orderItems, setOrderItems] = useState([]);
    const [showAddItems, setShowAddItems] = useState(false);
    const [menuCategories, setMenuCategories] = useState([]);
    const [menuItems, setMenuItems] = useState([]);
    
    useEffect(() => {
        setStatus(order?.status || 'preparing');
        setCustomerNote(order?.note || '');
        setOrderItems(order?.items || []);
    }, [order]);

    useEffect(() => {
        setMenuCategories(categories);
    }, [categories]);
    useEffect(() => {
        setMenuItems(menu);
    }, [menu]);

    if (!isOpen) return null;

    const handleQuantityChange = (itemId, change) => {
        setOrderItems(items => 
            items.map(item => {
                if (item.id === itemId) {
                    const newQty = Math.max(0, item.quantity + change);
                    return { ...item, quantity: newQty };
                }
                return item;
            }).filter(item => item.quantity > 0) // Remove if changed quantity to 0
        );
    };

    const handleRemoveItem = (itemId) => {
        setOrderItems(items => items.filter(item => item.id !== itemId));
    };

    const handleSaveChanges = async () => {
        if (onSave && order?.id) {
            await onSave(order.id, {
                status: status, 
                customerNote: customerNote, 
                orderItems: orderItems 
            });
        }
        onClose();
    };

    const handleCancelOrder = async () => {
        if (window.confirm('Are you sure you want to cancel this order?')) {
            if (onCancel && order?.id) {
                await onCancel(order.id);
            }
            onClose();
        }
    };

    const handleMarkDelivered = async () => {
        if (onMarkDelivered && order?.id) {
            await onMarkDelivered(order.id);
        }
        onClose();
    };

    const formatPrice = (price) => {
        return `£${Number(price / 100).toFixed(2)}`;
    };

    const formatTime = (date) => {
        if (!date) return '(Live Time)';
        return new Date(date).toLocaleString('en-GB', { 
            hour: '2-digit',
            minute: '2-digit',
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        });
    };

    const handleAddItem = (menuItem) => {
        setOrderItems(items => {
            return [
                ...items,
                {
                    id: menuItem.id,
                    name: menuItem.name,
                    price: menuItem.price,
                    quantity: 1
                }
            ];
        });
    }

    return (
        <div className="edit-order-overlay" onClick={onClose}>
            <div className="edit-order-container" onClick={(e) => e.stopPropagation()}>
                <header className="edit-order-header">
                    <span className="edit-order-header-icon">🔔</span>
                    <h2>Edit Order</h2>
                    <button className="edit-order-close-btn" onClick={onClose}>×</button>
                </header>

                <div className="edit-order-body">
                    <div className="edit-order-info">
                        <div className="edit-order-info-left">
                            <span className="edit-order-table">
                                Table #{order?.table || '(no.)'} - Order ID: [{order?.id || 'xxxx'}]
                            </span>
                        </div>
                        <div className="edit-order-info-right">
                            <span className="edit-order-time">{formatTime(new Date())}</span>
                            <span className="edit-order-timestamp">
                                Time Ordered: {formatTime(order?.creationTime)}
                            </span>
                        </div>
                    </div>

                    <div className="edit-order-form-section">
                        <div className="edit-order-form-group">
                            <label htmlFor="order-status">Status:</label>
                            <select 
                                id="order-status" 
                                name="status"
                                value={status}
                                onChange={(e) => setStatus(e.target.value)}
                            >
                                <option value="ordered">Ordered</option>
                                <option value="preparing">Preparing</option>
                                <option value="ready">Ready</option>
                                <option value="delivered">Delivered</option>
                                <option value="complete">Completed</option>
                                <option value="cancelled">Cancelled</option>
                            </select>
                        </div>

                        <div className="edit-order-form-group">
                            <label htmlFor="customer-notes">Customer Note:</label>
                            <textarea 
                                id="customer-notes" 
                                name="notes" 
                                rows="3"
                                value={customerNote}
                                onChange={(e) => setCustomerNote(e.target.value)}
                                placeholder="Add customer notes here..."
                            ></textarea>
                        </div>
                    </div>

                    <div className="edit-order-items-section">
                        <h3>Order Items</h3>
                        
                        <table className="edit-order-items-table">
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
                                            <td>{formatPrice(item.price*item.quantity || 0)}</td>
                                            <td>
                                                <div className="edit-order-quantity-control">
                                                    <button 
                                                        className="edit-order-qty-btn edit-order-qty-minus"
                                                        onClick={() => handleQuantityChange(item.id, -1)}
                                                    >
                                                        -
                                                    </button>
                                                    <span className="edit-order-qty-display">x{item.quantity || 0}</span>
                                                    <button 
                                                        className="edit-order-qty-btn edit-order-qty-plus"
                                                        onClick={() => handleQuantityChange(item.id, 1)}
                                                    >
                                                        +
                                                    </button>
                                                </div>
                                            </td>
                                            <td>
                                                <button 
                                                    className="edit-order-btn-remove"
                                                    onClick={() => handleRemoveItem(item.id)}
                                                >
                                                    Remove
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

                        <div className="edit-order-btn-add-items-container">
                            <button
                                className="edit-order-btn-add-items"
                                onClick={() => setShowAddItems(prev => !prev)}
                            >
                                + ADD ITEMS
                            </button>

                            {showAddItems && (
                                <div className="edit-order-btn-add-items-dropdown">
                                    {menuItems.length > 0 ? (
                                        [...menuItems]
                                            .filter(menuItem =>
                                                !orderItems.some(orderItem => orderItem.id == menuItem.id)
                                            )
                                            .sort((a, b) => {
                                                const catA = menuCategories.find(c => c.id == a.menuCategory.id);
                                                const catB = menuCategories.find(c => c.id == b.menuCategory.id);
                                                return Number(catA.displayOrder || 0) - Number(catB.displayOrder || 0);
                                            }).map(item => (
                                                <button
                                                    key={item.id}
                                                    className="edit-order-add-item edit-order-btn-primary"
                                                    onClick={() => handleAddItem(item)}
                                                >
                                                    <span>{item.name}</span>
                                                    <span>{formatPrice(item.price)}</span>
                                                </button>
                                            ))
                                    ) : (
                                        <div className="edit-order-add-item-empty">
                                            No menu items available
                                        </div>
                                    )}
                                </div>
                            )}
                        </div>
                    </div>
                </div>

                <footer className="edit-order-footer">
                    <button className="edit-order-btn-secondary" onClick={handleSaveChanges}>
                        Save Changes
                    </button>
                    <button className="edit-order-btn-danger" onClick={handleCancelOrder}>
                        Cancel Order
                    </button>
                    <button className="edit-order-btn-primary" onClick={handleMarkDelivered}>
                        Mark as Delivered
                    </button>
                    <button className="edit-order-btn-secondary" onClick={onClose}>
                        Back to Dashboard
                    </button>
                </footer>
            </div>
        </div>
    );
}

export default EditOrderModal;

