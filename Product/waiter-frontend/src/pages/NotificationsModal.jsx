import { useState } from 'react';
import './NotificationsModal.css';

// Notifications modal component – matches EditOrderModal structure and styling
function NotificationsModal({ isOpen, onClose, notifications: initialNotifications = [] }) {
    const [notifications, setNotifications] = useState(
        initialNotifications.length > 0
            ? initialNotifications
            : [
                  {
                      id: 1,
                      icon: '🔔',
                      title: 'New Order: Table #7',
                      description: 'An order has been placed at table #7',
                      time: '5 mins ago',
                      unread: true,
                  },
                  {
                      id: 2,
                      icon: '⚠️',
                      title: 'Menu Item Unavailable',
                      description: 'Chicken Taco is now marked unavailable',
                      time: '15 mins ago',
                      unread: true,
                  },
                  {
                      id: 3,
                      icon: '🔔',
                      title: 'Order Confirmed: Table #4',
                      description: 'Order #1026 at table #4 has been confirmed',
                      time: '2 hrs ago',
                      unread: false,
                  },
              ]
    );

    if (!isOpen) return null;

    const handleMarkAllRead = () => {
        setNotifications((prev) =>
            prev.map((n) => ({ ...n, unread: false }))
        );
    };

    const handleMarkRead = (id) => {
        setNotifications((prev) =>
            prev.map((n) => (n.id === id ? { ...n, unread: false } : n))
        );
    };

    return (
        <div className="notifications-overlay" onClick={onClose}>
            <div className="notifications-container" onClick={(e) => e.stopPropagation()}>
                <header className="notifications-header">
                    <span className="notifications-header-icon">🔔</span>
                    <h2>Notifications</h2>
                    <button className="notifications-close-btn" onClick={onClose}>×</button>
                </header>

                <div className="notifications-body">
                    {notifications.length > 0 ? (
                        <>
                            <div className="notifications-toolbar">
                                <button className="notifications-mark-all-btn" onClick={handleMarkAllRead}>
                                    Mark All as Read
                                </button>
                            </div>
                            <div className="notifications-list">
                            {notifications.map((notification) => (
                                <div
                                    key={notification.id}
                                    className={`notifications-item${notification.unread ? ' unread' : ''}`}
                                    onClick={() => handleMarkRead(notification.id)}
                                >
                                    <span className="notifications-item-icon">
                                        {notification.icon}
                                    </span>
                                    <div className="notifications-item-content">
                                        <p className="notifications-item-title">
                                            {notification.title}
                                        </p>
                                        <p className="notifications-item-description">
                                            {notification.description}
                                        </p>
                                    </div>
                                    <span className="notifications-item-time">
                                        {notification.time}
                                    </span>
                                </div>
                            ))}
                            </div>
                        </>
                    ) : (
                        <div className="notifications-empty">
                            No notifications to display.
                        </div>
                    )}
                </div>

                <footer className="notifications-footer">
                    <button className="notifications-btn-secondary" onClick={onClose}>
                        Back to Dashboard
                    </button>
                </footer>
            </div>
        </div>
    );
}

export default NotificationsModal;
