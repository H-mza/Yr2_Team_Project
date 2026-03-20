import React, { useState, useMemo } from 'react';
import './CompletedOrdersModal.css';

const DEMO_ORDERS = [
    { id: '#1026', table: '#7', timePlaced: '12:42 pm', timeDelivered: '18:42', total: 22.00, status: 'delivered' },
    { id: '#1025', table: '#3', timePlaced: '11:30 am', timeDelivered: '11:55', total: 15.50, status: 'delivered' },
    { id: '#1024', table: '#5', timePlaced: '11:10 am', timeDelivered: '11:38', total: 31.00, status: 'delivered' },
    { id: '#1023', table: '#2', timePlaced: '10:55 am', timeDelivered: '11:20', total: 18.75, status: 'delivered' },
    { id: '#1022', table: '#8', timePlaced: '10:30 am', timeDelivered: '10:58', total: 42.00, status: 'delivered' },
    { id: '#1021', table: '#1', timePlaced: '10:15 am', timeDelivered: '10:44', total: 9.50,  status: 'delivered' },
    { id: '#1020', table: '#4', timePlaced: '09:50 am', timeDelivered: '10:20', total: 27.25, status: 'delivered' },
    { id: '#1019', table: '#6', timePlaced: '09:30 am', timeDelivered: '10:05', total: 13.00, status: 'delivered' },
    { id: '#1018', table: '#9', timePlaced: '09:10 am', timeDelivered: '09:45', total: 55.00, status: 'delivered' },
    { id: '#1017', table: '#2', timePlaced: '08:55 am', timeDelivered: '09:30', total: 20.00, status: 'delivered' },
    { id: '#1016', table: '#3', timePlaced: '08:40 am', timeDelivered: '09:10', total: 11.50, status: 'delivered' },
];

const PAGE_SIZE = 8;

function CompletedOrdersModal({ isOpen, onClose, orders: initialOrders, waiterName, onViewOrder }) {
    if (!isOpen) return null;

    const orders = initialOrders && initialOrders.length > 0 ? initialOrders : DEMO_ORDERS;

    const [dateFilter, setDateFilter] = useState('today');
    const [tableFilter, setTableFilter] = useState('');
    const [statusFilter, setStatusFilter] = useState('');
    const [paymentFilter, setPaymentFilter] = useState('');
    const [searchQuery, setSearchQuery] = useState('');
    const [pendingSearch, setPendingSearch] = useState('');
    const [currentPage, setCurrentPage] = useState(1);

    const filtered = useMemo(() => {
        return orders.filter((o) => {
            if (tableFilter && o.table !== tableFilter) return false;
            if (statusFilter && o.status !== statusFilter) return false;
            if (searchQuery) {
                const q = searchQuery.toLowerCase();
                if (
                    !o.id.toLowerCase().includes(q) &&
                    !o.table.toLowerCase().includes(q)
                ) return false;
            }
            return true;
        });
    }, [orders, tableFilter, statusFilter, searchQuery]);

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

    const uniqueTables = [...new Set(orders.map((o) => o.table))].sort();

    return (
        <div className="completed-orders-overlay" onClick={onClose}>
            <div className="completed-orders-container" onClick={(e) => e.stopPropagation()}>

                <header className="completed-orders-header">
                    <div className="completed-orders-header-left">
                        <span className="completed-orders-notification-icon">🔔</span>
                        <h2>Welcome, ({waiterName || 'Waiter Name'})</h2>
                    </div>
                    <button className="completed-orders-btn-secondary" onClick={onClose}>
                        Back to Dashboard
                    </button>
                </header>

                <div className="completed-orders-body">
                    <h1 className="completed-orders-page-title">View Completed Orders</h1>

                    {/* Date + Search row */}
                    <div className="completed-orders-filters-row">
                        <div className="completed-orders-date-filters">
                            {['today', 'yesterday', 'last7days'].map((val, i) => (
                                <button
                                    key={val}
                                    className={`completed-orders-date-btn${dateFilter === val ? ' active' : ''}`}
                                    onClick={() => handleDateFilter(val)}
                                >
                                    {['Today', 'Yesterday', 'Last 7 Days'][i]}
                                </button>
                            ))}
                        </div>
                        <div className="completed-orders-search-box">
                            <input
                                type="text"
                                className="completed-orders-search-input"
                                placeholder="Search Orders..."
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
                        <span className="completed-orders-stat-item">Avg Service Time: <strong>26 mins</strong></span>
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
                                        <td>{order.timePlaced}</td>
                                        <td>{order.timeDelivered}</td>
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
