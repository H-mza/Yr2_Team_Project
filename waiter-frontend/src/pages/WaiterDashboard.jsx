import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './WaiterDashboard.css';
import EditOrderModal from './EditOrderModal';
import NotificationsModal from './NotificationsModal';
import ProfileModal from './ProfileModal';
import MenuAvailabilityModal from './MenuAvailabilityModal';
import CompletedOrdersModal from './CompletedOrdersModal';

// Waiter dashboard page component
function WaiterDashboard() {
    const navigate = useNavigate();
    const [waiterName] = useState('Waiter Name'); // TODO: Get from auth context
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isNotificationsOpen, setIsNotificationsOpen] = useState(false);
    const [isProfileOpen, setIsProfileOpen] = useState(false);
    const [isMenuAvailabilityOpen, setIsMenuAvailabilityOpen] = useState(false);
    const [isCompletedOrdersOpen, setIsCompletedOrdersOpen] = useState(false);
    const [selectedOrder, setSelectedOrder] = useState(null);

    // Sample orders data - TODO: Replace with API call
    const orders = [
        { id: 1024, table: 5, time: '12:01', status: 'ready', action: 'Mark Delivered' },
        { id: 1025, table: 7, time: '13:00', status: 'new', action: null },
        { id: 1026, table: 2, time: '12:20', status: 'preparing', action: null },
        { id: 1027, table: 1, time: '12:05', status: 'ready', action: 'Mark Delivered' },
        { id: 1028, table: 3, time: '12:08', status: 'new', action: null },
        { id: 1029, table: 4, time: '12:12', status: 'preparing', action: null },
        { id: 1030, table: 6, time: '12:14', status: 'ready', action: 'Mark Delivered' },
        { id: 1031, table: 8, time: '12:18', status: 'preparing', action: null },
        { id: 1032, table: 9, time: '12:22', status: 'new', action: null },
        { id: 1033, table: 10, time: '12:26', status: 'ready', action: 'Mark Delivered' },
        { id: 1034, table: 11, time: '12:30', status: 'new', action: null },
        { id: 1035, table: 12, time: '12:34', status: 'preparing', action: null },
    ];

    const handleBack = () => {
        navigate(-1); // Go back to previous page
    };

    const handleEdit = (orderId) => {
        // Find the order and add sample items
        const order = orders.find(o => o.id === orderId);
        if (order) {
            // Add sample items to order - TODO: Replace with API call
            const orderWithItems = {
                ...order,
                items: [
                    { id: 1, name: 'Chicken Taco', price: 5.50, quantity: 2 },
                    { id: 2, name: 'Beef Burrito', price: 7.00, quantity: 1 },
                ],
                notes: '',
                timeOrdered: new Date().toISOString(),
            };
            setSelectedOrder(orderWithItems);
            setIsModalOpen(true);
        }
    };

    const handleCloseModal = () => {
        setIsModalOpen(false);
        setSelectedOrder(null);
    };

    const handleMarkDelivered = (orderId) => {
        // TODO: Update order status
        console.log('Mark delivered:', orderId);
    };

    const handleResolveAlert = (tableNumber) => {
        // TODO: Resolve alert
        console.log('Resolve alert for table:', tableNumber);
    };

    const handleQuickAction = (action) => {
        // TODO: Handle quick actions
        console.log('Quick action:', action);
    };

    // Sample alerts data - TODO: Replace with API call
    const alerts = [
        { table: 2, message: 'Table 2 - Order Ready' },
        { table: 4, message: 'Table 4 - Call Waiter' },
        { table: 7, message: 'Table 7 - Customer Issues' },
    ];

    const getStatusClass = (status) => {
        switch (status) {
            case 'ready': return 'status-ready';
            case 'new': return 'status-new';
            case 'preparing': return 'status-preparing';
            default: return '';
        }
    };

    const getStatusText = (status) => {
        switch (status) {
            case 'ready': return 'Ready';
            case 'new': return 'New';
            case 'preparing': return 'Preparing';
            default: return status;
        }
    };

    return (
        <div className="waiter-dashboard-container">
            <header className="dashboard-header">
                <div className="header-left">
                    <img src="/yumlogo.png" alt="YUM Logo" className="restaurant-logo" />
                    <button className="back-btn" onClick={handleBack}>←</button>
                </div>
                <div className="header-center">
                    <span className="welcome-text">Welcome, {waiterName}</span>
                    <h1 className="page-title">Waiter Dashboard</h1>
                </div>
                <div className="header-right">
                    <button className="notification-btn" onClick={() => setIsNotificationsOpen(true)} aria-label="Notifications">🔔</button>
                    <button className="profile-btn" onClick={() => setIsProfileOpen(true)} aria-label="Profile">👤</button>
                </div>
            </header>

            <main className="dashboard-main">
                <section className="live-orders">
                    <h2>Live Orders</h2>

                    <div className="orders-table-container">
                        <table className="orders-table">
                            <thead>
                                <tr>
                                    <th>Table</th>
                                    <th>Order ID</th>
                                    <th>Time</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                {orders.map((order) => (
                                    <tr key={order.id}>
                                        <td>#{order.table}</td>
                                        <td>[{order.id}]</td>
                                        <td>{order.time}</td>
                                        <td>
                                            <button
                                                className="btn-edit"
                                                onClick={() => handleEdit(order.id)}
                                            >
                                                EDIT
                                            </button>
                                            <span className={`status-badge ${getStatusClass(order.status)}`}>
                                                {getStatusText(order.status)}
                                            </span>
                                        </td>
                                        <td>
                                            {order.action && (
                                                <button
                                                    className="btn-action"
                                                    onClick={() => handleMarkDelivered(order.id)}
                                                >
                                                    {order.action}
                                                </button>
                                            )}
                                        </td>
                                    </tr>
                                ))}
                                {/* Placeholder rows */}
                                {[1, 2, 3, 4, 5].map((i) => (
                                    <tr key={`placeholder-${i}`} className="row-faded">
                                        <td>(Table no.)</td>
                                        <td>[1027]</td>
                                        <td>(Time Ordered)</td>
                                        <td>
                                            <button className="btn-edit">EDIT</button>
                                            <span className="status-badge">(Status)</span>
                                        </td>
                                        <td>
                                            <button className="btn-action">(Action Delivered/ Bill Delivered)</button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </section>

                <aside className="sidebar">
                    <section className="alerts">
                        <h3>Alerts</h3>
                        <div className="alerts-content">
                            {alerts.map((alert, index) => (
                                <div key={index} className="alert-item">
                                    <span>{alert.message}</span>
                                    <span className="table-number">Table {alert.table}</span>
                                    <button
                                        className="btn-resolve"
                                        onClick={() => handleResolveAlert(alert.table)}
                                    >
                                        Resolve
                                    </button>
                                </div>
                            ))}
                            {/* Placeholder alert */}
                            <div className="alert-item">
                                <span>(Table no.) - (Command)</span>
                                <span className="table-number">(Table no.)</span>
                                <button className="btn-resolve">Resolve</button>
                            </div>
                        </div>
                    </section>

                    <section className="quick-actions">
                        <h3>Quick Actions</h3>
                        <div className="quick-actions-content">
                            <button
                                className="action-btn"
                                onClick={() => setIsMenuAvailabilityOpen(true)}
                            >
                                Update Menu Availability
                            </button>
                            <button
                                className="action-btn"
                                onClick={() => handleQuickAction('Send Alert To Team')}
                            >
                                Send Alert To Team
                            </button>
                            <button
                                className="action-btn"
                                onClick={() => setIsCompletedOrdersOpen(true)}
                            >
                                View Completed Orders
                            </button>
                        </div>
                    </section>
                </aside>
            </main>

            <EditOrderModal 
                isOpen={isModalOpen}
                onClose={handleCloseModal}
                order={selectedOrder}
            />
            <NotificationsModal
                isOpen={isNotificationsOpen}
                onClose={() => setIsNotificationsOpen(false)}
            />
            <ProfileModal
                isOpen={isProfileOpen}
                onClose={() => setIsProfileOpen(false)}
                user={{ name: waiterName, role: 'Waiter Account' }}
            />
            <MenuAvailabilityModal
                isOpen={isMenuAvailabilityOpen}
                onClose={() => setIsMenuAvailabilityOpen(false)}
            />
            <CompletedOrdersModal
                isOpen={isCompletedOrdersOpen}
                onClose={() => setIsCompletedOrdersOpen(false)}
                waiterName={waiterName}
            />
        </div>
    );
}

export default WaiterDashboard;

