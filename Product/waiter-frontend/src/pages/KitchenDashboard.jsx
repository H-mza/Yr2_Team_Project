import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './KitchenDashboard.css';
import ConfirmOrderModal from './ConfirmOrderModal';
import ProfileModal from './ProfileModal';
import ManagerProfileSettingsModal from './ManagerProfileSettingsModal';
import ManagerChangePasswordModal from './ManagerChangePasswordModal';
import {
    getKitchenOrders,
    subscribeToOrderReadyEvents,
    updateKitchenOrderStatus
} from '../services/kitchenDashboardService';

const API_BASE_URL = 'http://localhost:8080/api';

function KitchenDashboard() {
    const navigate = useNavigate();
    const [kitchenName, setKitchenName] = useState(sessionStorage.getItem('userName') || sessionStorage.getItem('userEmail') || 'Kitchen Staff');
    const [userId, setUserId] = useState(sessionStorage.getItem('userId'));
    const [email, setEmail] = useState(sessionStorage.getItem('userEmail'));
    const [isProfileOpen, setIsProfileOpen] = useState(false);
    const [isProfileSettingsOpen, setIsProfileSettingsOpen] = useState(false);
    const [isChangePasswordOpen, setIsChangePasswordOpen] = useState(false);
    const [liveTime, setLiveTime] = useState('00:00');
    const [selectedOrderId, setSelectedOrderId] = useState(null);
    const [isReadyModalOpen, setIsReadyModalOpen] = useState(false);
    const [orders, setOrders] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState('');
    const [liveStatus, setLiveStatus] = useState('connecting');

    const loadOrders = useCallback(async () => {
        try {
            setError('');
            const data = await getKitchenOrders();
            setOrders(data);
        } catch (err) {
            if (err.message == 'Please log in again.') {
                logout();
                return;
            }
            setError(err.message || 'Failed to load kitchen orders.');
        } finally {
            setIsLoading(false);
        }
    }, []);

    const formatTime = (t) => {
        return new Date(t).toLocaleString('en-GB', {
            hour: '2-digit',
            minute: '2-digit',
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        })
    }

    const logout = () => {
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('userEmail');
        sessionStorage.removeItem('userRoles');
        sessionStorage.removeItem('userName');
        setIsProfileOpen(false);
        navigate('/kitchen-login');
    }

    useEffect(() => {
        const updateLiveTime = () => {
            const now = new Date();
            setLiveTime(now.toLocaleString([], { hour: '2-digit', minute: '2-digit' }));
        };

        updateLiveTime();
        const timer = setInterval(updateLiveTime, 1000);
        return () => clearInterval(timer);
    }, []);

    useEffect(() => {
        loadOrders();

        setKitchenName(sessionStorage.getItem('userName') || sessionStorage.getItem('userEmail') || 'Kitchen Staff');
        setUserId(sessionStorage.getItem('userId'));
        setEmail(sessionStorage.getItem('userEmail'));

        const refresh = setInterval(loadOrders, 5000);

        const handleFocus = () => loadOrders();
        const handleVisibility = () => {
            if (document.visibilityState === 'visible') {
                loadOrders();
            }
        };

        window.addEventListener('focus', handleFocus);
        document.addEventListener('visibilitychange', handleVisibility);

        return () => {
            clearInterval(refresh);
            window.removeEventListener('focus', handleFocus);
            document.removeEventListener('visibilitychange', handleVisibility);
        };
    }, [loadOrders]);

    useEffect(() => {
        let source;
        let wasEverConnected = false;

        try {
            source = subscribeToOrderReadyEvents(() => {
                wasEverConnected = true;
                setLiveStatus('connected');
                loadOrders();
            });

            source.onopen = () => {
                wasEverConnected = true;
                setLiveStatus('connected');
            };

            source.onerror = () => {
                // EventSource cannot send Authorization headers. If stream never opened,
                // prefer explicit polling state over an endless reconnect indicator.
                setLiveStatus(wasEverConnected ? 'connecting' : 'fallback');
            };
        } catch (sseError) {
            setLiveStatus('fallback');
        }

        return () => {
            if (source) {
                source.close();
            }
        };
    }, [loadOrders]);

    const handleConfirmNewOrder = async (orderId) => {
        try {
            await updateKitchenOrderStatus(orderId, 'preparing');
            await loadOrders();
        } catch (err) {
            setError(err.message || 'Failed to confirm order.');
        }
    };

    const handleOpenMarkReady = (orderId) => {
        setSelectedOrderId(orderId);
        setIsReadyModalOpen(true);
    };

    const handleConfirmReady = () => {
        if (!selectedOrderId) {
            setIsReadyModalOpen(false);
            return;
        }

        updateKitchenOrderStatus(selectedOrderId, 'ready')
            .then(() => loadOrders())
            .catch((err) => setError(err.message || 'Failed to mark order as ready.'))
            .finally(() => {
                setIsReadyModalOpen(false);
                setSelectedOrderId(null);
            });
    };

    const selectedOrder = useMemo(
        () => orders.find((order) => order.id === selectedOrderId) || null,
        [orders, selectedOrderId]
    );

    const handleBack = () => {
        logout();
    };

    const renderOrderCard = (order) => {
        const isNew = order.status === 'new';
        const isPreparing = order.status === 'preparing';
        return (
            <article key={order.id} className="kitchen-order-card">
                <div className="kitchen-order-card-meta">
                    <span>#{order.table}</span>
                    <span>[{order.id}]</span>
                    <span>{formatTime(order.creationTime)}</span>
                </div>

                <div className="kitchen-order-card-items">
                    {order.items.map((item, index) => (
                        <div key={`${order.id}-${index}`} className="kitchen-order-item-row">
                            <p className="kitchen-order-item-name">{item.name}</p>
                        </div>
                    ))}
                </div>

                {order.note ? <p className="kitchen-order-free-notes">{order.note}</p> : null}

                {isNew && <button className="kitchen-order-action-btn" onClick={() => handleConfirmNewOrder(order.id)}>Confirm &gt;</button>}
                {isPreparing && <button className="kitchen-order-action-btn" onClick={() => handleOpenMarkReady(order.id)}>Mark Ready</button>}
                {order.status === 'ready' && <button className="kitchen-order-action-btn kitchen-order-action-disabled" disabled>Ready for Collection</button>}
            </article>
        );
    };

    return (
        <div className="kitchen-dashboard-container">
            <header className="kitchen-dashboard-header">
                <div className="kitchen-header-top-row">
                    <img src={`${import.meta.env.BASE_URL}yumlogo.png`} alt="YUM Logo" className="kitchen-restaurant-brand-logo" />
                    <span className="kitchen-welcome-text">Welcome, {kitchenName}</span>
                    <button className="kitchen-profile-btn" aria-label="Open profile" onClick={() => setIsProfileOpen(true)}>👤</button>
                </div>

                <div className="kitchen-header-title-row">
                    <button className="kitchen-back-btn" aria-label="Go back" onClick={handleBack}>←</button>
                    <h1 className="kitchen-page-title">Kitchen Dashboard</h1>
                    <span className={`kitchen-live-badge ${liveStatus === 'connected' ? 'is-connected' : liveStatus === 'fallback' ? 'is-fallback' : 'is-reconnecting'}`}>
                        {liveStatus === 'connected' ? 'Live connected' : liveStatus === 'fallback' ? 'Polling mode' : 'Reconnecting...'}
                    </span>
                    <span className="kitchen-live-time">[{liveTime}]</span>
                </div>
            </header>

            <main className="kitchen-board">
                <section className="kitchen-status-column">
                    <h2>New Orders</h2>
                    <div className="kitchen-status-column-body">
                        {orders.filter((o) => o.status === 'new').map(renderOrderCard)}
                        {orders.filter((o) => o.status === 'new').length === 0 && (
                            <p className="kitchen-empty-state">No new orders.</p>
                        )}
                    </div>
                </section>

                <section className="kitchen-status-column">
                    <h2>Preparing</h2>
                    <div className="kitchen-status-column-body">
                        {orders.filter((o) => o.status === 'preparing').map(renderOrderCard)}
                        {orders.filter((o) => o.status === 'preparing').length === 0 && (
                            <p className="kitchen-empty-state">No preparing orders.</p>
                        )}
                    </div>
                </section>

                <section className="kitchen-status-column">
                    <h2>Ready</h2>
                    <div className="kitchen-status-column-body">
                        {orders.filter((o) => o.status === 'ready').map(renderOrderCard)}
                        {orders.filter((o) => o.status === 'ready').length === 0 && (
                            <p className="kitchen-empty-state">No ready orders.</p>
                        )}
                    </div>
                </section>
            </main>

            {(isLoading || error) && (
                <div className="kitchen-dashboard-banner">
                    {isLoading ? 'Loading kitchen orders...' : error}
                </div>
            )}

            <ConfirmOrderModal
                isOpen={isReadyModalOpen}
                onClose={() => {
                    setIsReadyModalOpen(false);
                    setSelectedOrderId(null);
                }}
                onConfirm={handleConfirmReady}
                order={selectedOrder}
            />

            <ProfileModal
                isOpen={isProfileOpen}
                onClose={() => setIsProfileOpen(false)}
                user={{ name: kitchenName, role: 'Kitchen / Kitchen Account' }}
                onProfileSettings={() => {
                    setIsProfileOpen(false);
                    setIsProfileSettingsOpen(true);
                }}
                onChangePassword={() => {
                    setIsProfileOpen(false);
                    setIsChangePasswordOpen(true);
                }}
                onLogout={logout}
            />
            <ManagerProfileSettingsModal
                isOpen={isProfileSettingsOpen}
                onClose={() => setIsProfileSettingsOpen(false)}
                apiBaseUrl={API_BASE_URL}
                userId={userId}
                initialName={kitchenName}
                initialEmail={email}
                onSaved={(newName) => {
                    setKitchenName(newName);
                    sessionStorage.setItem('kitchenName', newName);
                }}
            />
            <ManagerChangePasswordModal
                isOpen={isChangePasswordOpen}
                onClose={() => setIsChangePasswordOpen(false)}
                apiBaseUrl={API_BASE_URL}
                userId={userId}
            />
        </div>
    );
}

export default KitchenDashboard;