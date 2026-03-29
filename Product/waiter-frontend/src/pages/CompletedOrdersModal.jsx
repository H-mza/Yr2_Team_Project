import React, { useState, useMemo } from 'react';
import './CompletedOrdersModal.css';

const PAGE_SIZE = 8;

function CompletedOrdersModal({ isOpen, onClose, orders, waiterName, onViewOrder }) {
    if (!isOpen) return null;

    const [dateFilter, setDateFilter] = useState('today');
    const [tableFilter, setTableFilter] = useState('');
    const [statusFilter, setStatusFilter] = useState('');
    const [paymentFilter, setPaymentFilter] = useState('');
    const [searchQuery, setSearchQuery] = useState('');
    const [pendingSearch, setPendingSearch] = useState('');
    const [currentPage, setCurrentPage] = useState(1);

    const dateFilterTime = () => {
        switch (dateFilter) {
            case 'today': {
                const d = new Date();
                d.setHours(0, 0, 0, 0);
                return [d.getTime(), Infinity];
            };
            case 'yesterday': {
                const d = new Date();
                d.setDate(d.getDate() - 1);
                d.setHours(0, 0, 0, 0);
                return [d.getTime(), d.getTime() + 86400 * 1000];
            };
            case 'last7days': {
                const d = new Date();
                d.setDate(d.getDate() - 7);
                d.setHours(0, 0, 0, 0);
                return [d.getTime(), Infinity];
            };
            default: return [0, Infinity];
        }
    }

    const filtered = useMemo(() => {
        return orders.filter((o) => {
            if (tableFilter && o.table !== tableFilter) return false;
            if (statusFilter && o.status !== statusFilter) return false;
            if (paymentFilter && o.paid !== (paymentFilter == 'paid')) return false;
            if (searchQuery) {
                const q = searchQuery.toLowerCase();
                if (
                    !o.id.toLowerCase().includes(q) &&
                    !o.table.toLowerCase().includes(q)
                ) return false;
            }
            if (dateFilter) {
                const selectedDateFilterTime = dateFilterTime();
                const orderCreationTime = new Date(o.creationTime).getTime()
                console.log(orderCreationTime, selectedDateFilterTime);
                if (selectedDateFilterTime[0] > orderCreationTime) return false;
                if (selectedDateFilterTime[1] < orderCreationTime) return false;
            }
            return true;
        });
    }, [orders, tableFilter, statusFilter, searchQuery, dateFilter]);

    const avgServiceTimeMins = useMemo(() => {
        if (!filtered.length) return 0;
        const totalMilliseconds = filtered.reduce((totalServiceTime, o) => {
            const creationTimeMilliseconds = new Date(o.creationTime).getTime();
            const completedTimeMilliseconds = new Date(o.completedTime).getTime();
            return totalServiceTime + (completedTimeMilliseconds - creationTimeMilliseconds);
        }, 0);
        return Math.floor(totalMilliseconds / 1000 / 60 / filtered.length);
    }, [filtered]);

    const totalPages = Math.ceil(filtered.length / PAGE_SIZE);
    const paginated = filtered.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

    const totalRevenue = filtered.reduce((sum, o) => sum + o.total, 0);

    const handleSearch = () => {
        setSearchQuery(pendingSearch);
        setCurrentPage(1);
    };

    const handleFilter = () => {
        setCurrentPage(1);
    };

    const handleDateFilter = (val) => {
        setDateFilter(val);
        setCurrentPage(1);
    };

    // Pennies to pounds - div by 100
    const formatPrice = (p) => `£${Number(p/100).toFixed(2)}`;
    const formatTime = (t) => {
        return new Date(t).toLocaleString('en-GB', {
            hour: '2-digit',
            minute: '2-digit',
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        })
    }

    const uniqueTables = [...new Set(orders.map((o) => o.table))].sort();

    return (
        <div className="completed-orders-overlay" onClick={onClose}>
            <div className="completed-orders-container" onClick={(e) => e.stopPropagation()}>

                <header className="completed-orders-header">
                    <div className="completed-orders-header-left">
                        <span className="completed-orders-notification-icon">🔔</span>
                        <h2>View Completed Orders</h2>
                    </div>
                    <button className="completed-orders-btn-secondary" onClick={onClose}>
                        Back to Dashboard
                    </button>
                </header>

                <div className="completed-orders-body">
                    {/* Date + Search row */}
                    <div className="completed-orders-filters-row">
                        <div className="completed-orders-date-filters">
                            {['today', 'yesterday', 'last7days', 'all'].map((val, i) => (
                                <button
                                    key={val}
                                    className={`completed-orders-date-btn${dateFilter === val ? ' active' : ''}`}
                                    onClick={() => handleDateFilter(val)}
                                >
                                    {['Today', 'Yesterday', 'Last 7 Days', 'All'][i]}
                                </button>
                            ))}
                        </div>
                        <div className="completed-orders-search-box">
                            <input
                                type="text"
                                className="completed-orders-search-input"
                                placeholder="Search by ID/Table"
                                value={pendingSearch}
                                onChange={(e) => setPendingSearch(e.target.value)}
                                onKeyDown={(e) => e.key === 'Enter' && handleSearch()}
                            />
                            <button className="completed-orders-search-btn" onClick={handleSearch}>🔍</button>
                        </div>
                    </div>

                    {/* Dropdown filters row */}
                    <div className="completed-orders-dropdown-row">
                        <select
                            className="completed-orders-filter-select"
                            value={tableFilter}
                            onChange={(e) => setTableFilter(e.target.value)}
                        >
                            <option value="">Table</option>
                            {uniqueTables.map((t) => (
                                <option key={t} value={t}>{t}</option>
                            ))}
                        </select>

                        <select
                            className="completed-orders-filter-select"
                            value={statusFilter}
                            onChange={(e) => setStatusFilter(e.target.value)}
                        >
                            <option value="">Status</option>
                            <option value="delivered">Delivered</option>
                            <option value="cancelled">Cancelled</option>
                        </select>

                        <select
                            className="completed-orders-filter-select"
                            value={paymentFilter}
                            onChange={(e) => setPaymentFilter(e.target.value)}
                        >
                            <option value="">Payment Status</option>
                            <option value="paid">Paid</option>
                            <option value="unpaid">Unpaid</option>
                        </select>

                        <button className="completed-orders-btn-filter" onClick={handleFilter}>Filter</button>
                    </div>

                    {/* Stats bar */}
                    <div className="completed-orders-stats-bar">
                        <span className="completed-orders-stat-item">Orders Completed: <strong>{filtered.length}</strong></span>
                        <span className="completed-orders-stat-divider">|</span>
                        <span className="completed-orders-stat-item">Avg Service Time: <strong>{avgServiceTimeMins.toString() + " min" + (avgServiceTimeMins != 1 && "s")}</strong></span>
                        <span className="completed-orders-stat-divider">|</span>
                        <span className="completed-orders-stat-item">Revenue: <strong>{formatPrice(totalRevenue)}</strong></span>
                    </div>

                    {/* Table */}
                    <table className="completed-orders-table">
                        <thead>
                            <tr>
                                <th>Order ID</th>
                                <th>Table</th>
                                <th>Time Placed</th>
                                <th>Time Delivered</th>
                                <th>Total</th>
                                <th>Status</th>
                                <th>Details</th>
                            </tr>
                        </thead>
                        <tbody>
                            {paginated.length > 0 ? (
                                paginated.map((order) => (
                                    <tr key={order.id}>
                                        <td>{order.id}</td>
                                        <td>{order.table}</td>
                                        <td>{formatTime(order.creationTime)}</td>
                                        <td>{order.completedTime ? formatTime(order.completedTime) : '-'}</td>
                                        <td>{formatPrice(order.total)}</td>
                                        <td>
                                            <span className={`completed-orders-status-badge ${order.status}`}>
                                                {order.status.charAt(0).toUpperCase() + order.status.slice(1)}
                                            </span>
                                        </td>
                                        <td>
                                            <button
                                                className="completed-orders-btn-view"
                                                onClick={() => onViewOrder && onViewOrder(order)}
                                            >
                                                View
                                            </button>
                                        </td>
                                    </tr>
                                ))
                            ) : (
                                <tr>
                                    <td colSpan={7} style={{ textAlign: 'center', padding: '25px', opacity: 0.6 }}>
                                        No orders found.
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>

                    {/* Pagination */}
                    {totalPages > 1 && (
                        <div className="completed-orders-pagination">
                            <button
                                className="completed-orders-page-btn"
                                onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                                disabled={currentPage === 1}
                            >
                                ‹
                            </button>
                            {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => (
                                <button
                                    key={page}
                                    className={`completed-orders-page-btn${currentPage === page ? ' active' : ''}`}
                                    onClick={() => setCurrentPage(page)}
                                >
                                    {page}
                                </button>
                            ))}
                            <button
                                className="completed-orders-page-btn"
                                onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
                                disabled={currentPage === totalPages}
                            >
                                ›
                            </button>
                        </div>
                    )}
                </div>

            </div>
        </div>
    );
}

export default CompletedOrdersModal;
