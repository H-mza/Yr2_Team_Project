import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './KitchenDashboard.css';
import ConfirmOrderModal from './ConfirmOrderModal';
import ProfileModal from './ProfileModal';

function KitchenDashboard() {
    const navigate = useNavigate();
    const [kitchenName] = useState('Kitchen Staff Name');
    const [liveTime, setLiveTime] = useState('00:00');
    const [selectedOrderId, setSelectedOrderId] = useState(null);
    const [isReadyModalOpen, setIsReadyModalOpen] = useState(false);
    const [isProfileOpen, setIsProfileOpen] = useState(false);
    const [orders, setOrders] = useState([
        {
            id: 1026,
            table: 7,
            time: '13:00',
            status: 'new',
            items: [
                { name: 'Margherita Pizza', note: '(no) Cheese' },
                { name: 'Loaded Fries', note: '(extra) Cheese' },
            ],
            notes: 'No onion on pizza'
        },
        {
            id: 'OrderID1',
            table: '[tableno.]',
            time: 'Time ordered',
            status: 'new',
            items: [
                { name: 'Order Item', note: 'Order Notes' },
                { name: 'XXXXXXXXXX', note: 'xxxxxxxxxx' },
            ],
            notes: 'Extra Notes'
        },
        {
            id: 1024,
            table: 5,
            time: '12:45',
            status: 'preparing',
            items: [
                { name: 'Pepperoni Pizza', note: '(extra) Cheese' },
                { name: 'Sweet Potato Fries', note: '' },
            ],
            notes: 'Serve fries first'
        },
        {
            id: 'OrderID2',
            table: '[tableno.]',
            time: 'Time ordered',
            status: 'preparing',
            items: [
                { name: 'Order Item', note: 'Order Notes' },
                { name: 'XXXXXXXXXX', note: 'xxxxxxxxxx' },
            ],
            notes: 'Extra Notes'
        },
        {
            id: 1021,
            table: 1,
            time: '12:00',
            status: 'ready',
            items: [
                { name: 'Pepperoni Pizza', note: '(extra) Cheese' },
                { name: 'Fries', note: '' },
            ],
            notes: ''
        },
    ]);

    useEffect(() => {
        const updateLiveTime = () => {
            const now = new Date();
            setLiveTime(now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }));
        };

        updateLiveTime();
        const timer = setInterval(updateLiveTime, 1000);
        return () => clearInterval(timer);
    }, []);

    const handleConfirmNewOrder = (orderId) => {
        setOrders((previous) => previous.map((order) => (
            order.id === orderId ? { ...order, status: 'preparing' } : order
        )));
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

        setOrders((previous) => previous.map((order) => (
            order.id === selectedOrderId ? { ...order, status: 'ready' } : order
        )));
        setIsReadyModalOpen(false);
        setSelectedOrderId(null);
    };

    const selectedOrder = useMemo(
        () => orders.find((order) => order.id === selectedOrderId) || null,
        [orders, selectedOrderId]
    );

    const handleBack = () => {
        navigate(-1);
    };

    const renderOrderCard = (order) => {
        const isNew = order.status === 'new';
        const isPreparing = order.status === 'preparing';
        const isPlaceholderOrder = order.id === 'OrderID1' || order.id === 'OrderID2';

        return (
            <article key={order.id} className={`kitchen-order-card${isPlaceholderOrder ? ' kitchen-order-card-faded' : ''}`}>
                <div className="kitchen-order-card-meta">
                    <span>#{order.table}</span>
                    <span>[{order.id}]</span>
                    <span>{order.time}</span>
                </div>

                <div className="kitchen-order-card-items">
                    {order.items.map((item, index) => (
                        <div key={`${order.id}-${index}`} className="kitchen-order-item-row">
                            <p className="kitchen-order-item-name">{item.name}</p>
                            {item.note ? <p className="kitchen-order-item-note">{item.note}</p> : null}
                        </div>
                    ))}
                </div>

                {order.notes ? <p className="kitchen-order-free-notes">{order.notes}</p> : null}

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
                    <span className="kitchen-welcome-text">Welcome, ({kitchenName})</span>
                    <button className="kitchen-profile-btn" aria-label="Open profile" onClick={() => setIsProfileOpen(true)}>👤</button>
                </div>

                <div className="kitchen-header-title-row">
                    <button className="kitchen-back-btn" aria-label="Go back" onClick={handleBack}>←</button>
                    <h1 className="kitchen-page-title">Kitchen Dashboard</h1>
                    <span className="kitchen-live-time">[{liveTime}]</span>
                </div>
            </header>

            <main className="kitchen-board">
                <section className="kitchen-status-column">
                    <h2>New Orders</h2>
                    <div className="kitchen-status-column-body">
                        {orders.filter((o) => o.status === 'new').map(renderOrderCard)}
                    </div>
                </section>

                <section className="kitchen-status-column">
                    <h2>Preparing</h2>
                    <div className="kitchen-status-column-body">
                        {orders.filter((o) => o.status === 'preparing').map(renderOrderCard)}
                    </div>
                </section>

                <section className="kitchen-status-column">
                    <h2>Ready</h2>
                    <div className="kitchen-status-column-body">
                        {orders.filter((o) => o.status === 'ready').map(renderOrderCard)}
                    </div>
                </section>
            </main>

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
                user={{ name: kitchenName, role: 'Kitchen Staff Account' }}
                onLogout={() => {
                    setIsProfileOpen(false);
                    navigate('/kitchen-login');
                }}
            />
        </div>
    );
}

export default KitchenDashboard;