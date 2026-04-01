import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './WaiterDashboard.css';
import EditOrderModal from './EditOrderModal';
import NotificationsModal from './NotificationsModal';
import ProfileModal from './ProfileModal';
import ManagerProfileSettingsModal from './ManagerProfileSettingsModal';
import ManagerChangePasswordModal from './ManagerChangePasswordModal';
import MenuAvailabilityModal from './MenuAvailabilityModal';
import CompletedOrdersModal from './CompletedOrdersModal';
import {
    createAlert,
    getDashboardOrders,
    getOpenAlerts,
    resolveAlert,
    updateMenuItem,
    updateOrderItem,
    updateMenuItemImage,
    updateOrderStatus,
    updateMenuItemCategory,
    addMenuItemAllergen,
    removeMenuItemAllergen,
    addMenuItemDietaryRestriction,
    removeMenuItemDietaryRestriction,
    deleteMenuItem,
    addNewMenuItem,
    assignWaiter,
    updateNote
} from '../services/waiterDashboardService';
import {getAllMenuItems, getAllCategories, getAllDietaryRestrictions, getAllAllergens} from '../services/menuService';

const API_BASE_URL = 'http://localhost:8080/api';

// Waiter dashboard page component
function WaiterDashboard() {
    const DASHBOARD_REFRESH_MS = 5000;
    const navigate = useNavigate();
    const [waiterName, setWaiterName] = useState(sessionStorage.getItem('userName') || sessionStorage.getItem('userEmail') || 'Waiter');
    const [userId, setUserId] = useState(sessionStorage.getItem('userId'));
    const [email, setEmail] = useState(sessionStorage.getItem('userEmail'));
    const [isProfileOpen, setIsProfileOpen] = useState(false);
    const [isProfileSettingsOpen, setIsProfileSettingsOpen] = useState(false);
    const [isChangePasswordOpen, setIsChangePasswordOpen] = useState(false);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isNotificationsOpen, setIsNotificationsOpen] = useState(false);
    const [isMenuAvailabilityOpen, setIsMenuAvailabilityOpen] = useState(false);
    const [isCompletedOrdersOpen, setIsCompletedOrdersOpen] = useState(false);
    const [selectedOrder, setSelectedOrder] = useState(null);
    const [orders, setOrders] = useState([]);
    const [alerts, setAlerts] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState('');

    const [menuItems, setMenuItems] = useState([]);
    const [menuCategories, setMenuCategories] = useState([]);
    const [allergens, setAllergens] = useState([]);
    const [dietaryRestrictions, setDietaryRestrictions] = useState([]);

    const loadDashboardData = async () => {
        try {
            setError('');
            const [ordersData, alertsData] = await Promise.all([
                getDashboardOrders(),
                getOpenAlerts(),
            ]);

            const [items, cats, dietaryList, allergenList] = await Promise.all([
                getAllMenuItems(),
                getAllCategories(),
                getAllDietaryRestrictions(),
                getAllAllergens()
            ]);

            setWaiterName(sessionStorage.getItem('userName') || sessionStorage.getItem('userEmail') || 'Kitchen Staff');
            setUserId(sessionStorage.getItem('userId'));
            setEmail(sessionStorage.getItem('userEmail'));

            setOrders(ordersData);
            setAlerts(alertsData);
            setMenuItems(items);
            setMenuCategories(cats);
            setDietaryRestrictions(dietaryList);
            setAllergens(allergenList);
        } catch (err) {
            if (err.message == 'Please log in again.') {
                handleLogout();
                return;
            }
            setError(err.message || 'Failed to load dashboard data.');
        } finally {
            setIsLoading(false);
        }
    };

    const formatTime = (t) => {
        return new Date(t).toLocaleString('en-GB', {
            hour: '2-digit',
            minute: '2-digit',
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        })
    }

    useEffect(() => {
        loadDashboardData();

        const refreshTimer = setInterval(() => {
            loadDashboardData();
        }, DASHBOARD_REFRESH_MS);

        const handleFocusRefresh = () => {
            loadDashboardData();
        };

        const handleVisibilityRefresh = () => {
            if (document.visibilityState === 'visible') {
                loadDashboardData();
            }
        };

        window.addEventListener('focus', handleFocusRefresh);
        document.addEventListener('visibilitychange', handleVisibilityRefresh);

        return () => {
            clearInterval(refreshTimer);
            window.removeEventListener('focus', handleFocusRefresh);
            document.removeEventListener('visibilitychange', handleVisibilityRefresh);
        };
    }, []);

    const liveOrders = useMemo(
        () => orders.filter((order) => !['cancelled', 'complete'].includes(order.status)),
        [orders]
    );

    const completedOrders = useMemo(
        () => orders.filter((order) => ['cancelled', 'complete'].includes(order.status)).map((order) => ({
            id: `#${order.id}`,
            table: `#${order.table}`,
            creationTime: order.creationTime,
            completedTime: order.completedTime,
            total: (order.items || []).reduce((sum, item) => sum + (item.price * item.quantity), 0),
            status: order.status === 'complete' ? 'delivered' : order.status,
            paid: order.paid
        })),
        [orders]
    );

    const notifications = useMemo(
        () => alerts.map((alert) => ({
            id: alert.id,
            icon: '🔔',
            title: `Alert: Table #${alert.tableNumber}`,
            description: alert.description || 'Customer needs assistance',
            time: alert.createdAt
                ? new Date(alert.createdAt).toLocaleString('en-GB', { hour: '2-digit', minute: '2-digit' })
                : 'Now',
            unread: true,
        })),
        [alerts]
    );

    const profileUser = useMemo(() => {
        let roleLabel = 'Waiter Account';
        try {
            const roles = JSON.parse(sessionStorage.getItem('userRoles') || '[]');
            if (roles.includes('ROLE_ADMIN')) {
                roleLabel = 'Admin Account';
            } else if (roles.includes('ROLE_WAITER')) {
                roleLabel = 'Waiter Account';
            } else if (roles.length > 0) {
                roleLabel = String(roles[0]).replace('ROLE_', '').replace('_', ' ');
            }
        } catch (error) {
            roleLabel = 'Waiter Account';
        }

        return {
            name: waiterName,
            role: roleLabel,
        };
    }, [waiterName]);

    const handleLogout = () => {
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('userEmail');
        sessionStorage.removeItem('userRoles');
        sessionStorage.removeItem('userName');
        navigate('/waiter-login');
    };

    const handleEdit = (orderId) => {
        const order = orders.find(o => o.id === orderId);
        if (order) {
            setSelectedOrder(order);
            setIsModalOpen(true);
        }
    };

    const handleCloseModal = () => {
        setIsModalOpen(false);
        setSelectedOrder(null);
    };

    const handleMarkDelivered = async (orderId) => {
        try {
            await updateOrderStatus(orderId, 'delivered');
            await loadDashboardData();
        } catch (err) {
            setError(err.message || 'Failed to mark order as delivered.');
        }
    };

    const handleClaimOrder = async (orderId) => {
        await assignWaiter(orderId);
        await loadDashboardData();
    }

    const handleResolveAlert = async (alertId) => {
        try {
            await resolveAlert(alertId);
            await loadDashboardData();
        } catch (err) {
            setError(err.message || 'Failed to resolve alert.');
        }
    };

    const handleQuickAction = async (action) => {
        if (action !== 'Send Alert To Team') {
            return;
        }

        const tableInput = window.prompt('Enter table number for the alert:');
        if (!tableInput) {
            return;
        }

        const tableNumber = Number(tableInput);
        if (!Number.isInteger(tableNumber) || tableNumber < 1) {
            setError('Please enter a valid table number.');
            return;
        }

        const description = window.prompt('Enter alert message:', 'Waiter assistance requested');
        if (!description || !description.trim()) {
            setError('Alert description is required.');
            return;
        }

        try {
            await createAlert(tableNumber, description.trim());
            await loadDashboardData();
        } catch (err) {
            setError(err.message || 'Failed to send alert.');
        }
    };

    const handleSaveOrderChanges = async (orderId, changes) => {
        const order = orders.find((o) => o.id === orderId);
        if (!order) {
            return;
        }

        if (changes.status !== order.status) {
            await updateOrderStatus(orderId, changes.status);
        }

        if (changes.customerNote !== order.customerNote) {
            await updateNote(orderId, changes.customerNote);
        }

        const nextItems = changes.orderItems || [];
        const nextMap = new Map(nextItems.map((item) => [item.id, item.quantity]));

        for (const item of nextItems) {
            await updateOrderItem(orderId, item.id, item.quantity);
        }

        for (const item of order.items || []) {
            if (!nextMap.has(item.id)) {
                await updateOrderItem(orderId, item.id, 0);
            }
        }

        await loadDashboardData();
    };

    const handleCancelOrder = async (orderId) => {
        await updateOrderStatus(orderId, 'cancelled');
        await loadDashboardData();
    };

    const handleSaveMenuAvailability = async (
        nextMenuData, 
        changedImages, 
        changedMenuCategories, 
        addedAllergens, 
        addedDietaryRestrictions, 
        removedAllergens,
        removedDietaryRestrictions,
        deletedItemIds
    ) => {
        for (const item of nextMenuData) {
            await updateMenuItem(item);
        }
        for (const itemId in changedImages) {
            await updateMenuItemImage(Number(itemId), changedImages[itemId]);
        }
        for (const itemId in changedMenuCategories) {
            await setItemCategory(itemId, changedMenuCategories[itemId].id);
        }
        for (const itemId in addedAllergens) {
            for (const allergenId of addedAllergens[itemId]) {
                await addItemAllergen(itemId, allergenId);
            }
        }
        for (const itemId in addedDietaryRestrictions) {
            for (const dietaryRestrictionId of addedDietaryRestrictions[itemId]) {
                await addItemDietaryRestriction(itemId, dietaryRestrictionId);
            }
        }
        for (const itemId in removedAllergens) {
            for (const allergenId of removedAllergens[itemId]) {
                await removeItemAllergen(itemId, allergenId);
            }
        }
        for (const itemId in removedDietaryRestrictions) {
            for (const dietaryRestrictionId of removedDietaryRestrictions[itemId]) {
                await removeItemDietaryRestriction(itemId, dietaryRestrictionId);
            }
        }
        for (const itemId of deletedItemIds) {
            await deleteItem(itemId);
        }
        await loadDashboardData();
    };

    const setItemImage = async (itemId, file) => {
        await updateMenuItemImage(itemId, file);
        await loadDashboardData();
    }

    const setItemCategory = async (itemId, categoryId) => {
        await updateMenuItemCategory(itemId, categoryId);
        await loadDashboardData();
    }

    const addItemAllergen = async (itemId, allergenId) => {
        await addMenuItemAllergen(itemId, allergenId);
        await loadDashboardData();
    }
    const removeItemAllergen = async (itemId, allergenId) => {
        await removeMenuItemAllergen(itemId, allergenId);
        await loadDashboardData();
    }

    const addItemDietaryRestriction = async (itemId, dietaryRestrictionId) => {
        await addMenuItemDietaryRestriction(itemId, dietaryRestrictionId);
        await loadDashboardData();
    }
    const removeItemDietaryRestriction = async (itemId, dietaryRestrictionId) => {
        await removeMenuItemDietaryRestriction(itemId, dietaryRestrictionId);
        await loadDashboardData();
    }

    const deleteItem = async (itemId) => {
        await deleteMenuItem(itemId);
        await loadDashboardData();
    }

    const addNewItem = async (menuItem) => {
        await addNewMenuItem(menuItem)
        await loadDashboardData();
    }

    const getStatusClass = (status) => {
        switch (status) {
            case 'new': return 'waiter-status-new';
            case 'preparing': return 'waiter-status-preparing';
            case 'ready': return 'waiter-status-ready';
            case 'dellivered': return 'waiter-status-delivered';
            case 'complete': return 'waiter-status-completed';
            case 'cancelled': return 'waiter-status-cancelled';
            default: return '';
        }
    };

    const getStatusText = (status) => {
        switch (status) {
            case 'new': return 'Ordered';
            case 'preparing': return 'Preparing';
            case 'ready': return 'Ready';
            case 'delivered': return 'Delivered';
            case 'complete': return 'Completed';
            case 'cancelled': return 'Cancelled';
            default: return status;
        }
    };

    return (
        <div className="waiter-dashboard-container">
            <header className="waiter-dashboard-header">
                <div className="waiter-header-left">
                    <img src={`${import.meta.env.BASE_URL}yumlogo.png`} alt="YUM Logo" className="waiter-dashboard-restaurant-logo" />
                    <button className="waiter-back-btn" onClick={handleLogout}>←</button>
                </div>
                <div className="waiter-header-center">
                    <span className="waiter-welcome-text">Welcome, {waiterName}</span>
                    <h1 className="waiter-dashboard-page-title">Waiter Dashboard</h1>
                </div>
                <div className="waiter-header-right">
                    <button className="waiter-notification-btn" onClick={() => setIsNotificationsOpen(true)} aria-label="Notifications">🔔</button>
                    <button className="waiter-profile-btn" onClick={() => setIsProfileOpen(true)} aria-label="Profile">👤</button>
                </div>
            </header>

            <main className="waiter-dashboard-main">
                <section className="waiter-live-orders">
                    <h2>Live Orders</h2>

                    <div className="waiter-orders-table-container">
                        <table className="waiter-orders-table">
                            <thead>
                                <tr>
                                    <th>Table</th>
                                    <th>Order ID</th>
                                    <th>Order Time</th>
                                    <th>Paid</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                {liveOrders.map((order) => (
                                    <tr key={order.id}>
                                        <td>#{order.table}</td>
                                        <td>[{order.id}]</td>
                                        <td>{formatTime(order.creationTime)}</td>
                                        <td>{order.paid ? "Yes" : "No"}</td>
                                        <td>
                                            <button
                                                className="waiter-btn-edit"
                                                onClick={() => handleEdit(order.id)}
                                            >
                                                EDIT
                                            </button>
                                            <span className={`waiter-status-badge ${getStatusClass(order.status)}`}>
                                                {getStatusText(order.status)}
                                            </span>
                                        </td>
                                        <td>
                                            {
                                            order.waiter ?
                                                "Claimed by " + order.waiter.name
                                            :
                                                <button
                                                    className="waiter-btn-action"
                                                    onClick={() => handleClaimOrder(order.id)}
                                                >
                                                    Claim Order
                                                </button>
                                            }
                                        </td>
                                    </tr>
                                ))}
                                {liveOrders.length === 0 && (
                                    <tr>
                                        <td colSpan="5" className="waiter-empty-cell">No live orders.</td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>
                </section>

                <aside className="waiter-sidebar">
                    <section className="waiter-alerts">
                        <h3>Alerts</h3>
                        <div className="waiter-alerts-content">
                            {alerts.map((alert) => (
                                <div key={alert.id} className="waiter-alert-item">
                                    <span>{alert.description || `Alert for table ${alert.tableNumber}`}</span>
                                    <span className="waiter-table-number">Table {alert.tableNumber}</span>
                                    <button
                                        className="waiter-btn-resolve"
                                        onClick={() => handleResolveAlert(alert.id)}
                                    >
                                        Resolve
                                    </button>
                                </div>
                            ))}
                            {alerts.length === 0 && (
                                <div className="waiter-alert-item">
                                    <span>No open alerts.</span>
                                </div>
                            )}
                        </div>
                    </section>

                    <section className="waiter-quick-actions">
                        <h3>Quick Actions</h3>
                        <div className="waiter-quick-actions-content">
                            <button
                                className="waiter-action-btn"
                                onClick={() => setIsMenuAvailabilityOpen(true)}
                            >
                               Edit menu ({menuItems.length} items)
                            </button>
                            <button
                                className="waiter-action-btn"
                                onClick={() => handleQuickAction('Send Alert To Team')}
                            >
                                Send Alert To Team ({alerts.length} open)
                            </button>
                            <button
                                className="waiter-action-btn"
                                onClick={() => setIsCompletedOrdersOpen(true)}
                            >
                                View Completed Orders ({completedOrders.length})
                            </button>
                        </div>
                    </section>
                </aside>
            </main>

            {(isLoading || error) && (
                <div className="waiter-dashboard-banner">
                    {isLoading ? 'Loading dashboard...' : error}
                </div>
            )}

            <EditOrderModal 
                categories={menuCategories}
                menu={menuItems}
                isOpen={isModalOpen}
                onClose={handleCloseModal}
                order={selectedOrder}
                onSave={handleSaveOrderChanges}
                onCancel={handleCancelOrder}
                onMarkDelivered={handleMarkDelivered}
            />
            <NotificationsModal
                isOpen={isNotificationsOpen}
                onClose={() => setIsNotificationsOpen(false)}
                notifications={notifications}
            />
            <ProfileModal
                isOpen={isProfileOpen}
                onClose={() => setIsProfileOpen(false)}
                user={{ name: waiterName, role: 'Waiter / Waiter Account' }}
                onProfileSettings={() => {
                    setIsProfileOpen(false);
                    setIsProfileSettingsOpen(true);
                }}
                onChangePassword={() => {
                    setIsProfileOpen(false);
                    setIsChangePasswordOpen(true);
                }}
                onLogout={handleLogout}
            />
            <ManagerProfileSettingsModal
                isOpen={isProfileSettingsOpen}
                onClose={() => setIsProfileSettingsOpen(false)}
                apiBaseUrl={API_BASE_URL}
                userId={userId}
                initialName={waiterName}
                initialEmail={email}
                onSaved={(newName) => {
                    setWaiterName(newName);
                    sessionStorage.setItem('waiterName', newName);
                }}
            />
            <ManagerChangePasswordModal
                isOpen={isChangePasswordOpen}
                onClose={() => setIsChangePasswordOpen(false)}
                apiBaseUrl={API_BASE_URL}
                userId={userId}
            />
            <MenuAvailabilityModal
                isOpen={isMenuAvailabilityOpen}
                onClose={() => setIsMenuAvailabilityOpen(false)}
                menu={menuItems}
                c={menuCategories}
                a={allergens}
                d={dietaryRestrictions}
                onSave={handleSaveMenuAvailability}
                addNewMenuItem={addNewItem}
            />
            <CompletedOrdersModal
                isOpen={isCompletedOrdersOpen}
                onClose={() => setIsCompletedOrdersOpen(false)}
                orders={completedOrders}
                waiterName={waiterName}
            />
        </div>
    );
}

export default WaiterDashboard;

