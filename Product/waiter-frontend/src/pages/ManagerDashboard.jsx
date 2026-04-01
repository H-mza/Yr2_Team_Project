import React, { useState, useEffect, useCallback, useRef, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import './ManagerDashboard.css';
import ProfileModal from './ProfileModal';
import ManagerProfileSettingsModal from './ManagerProfileSettingsModal';
import ManagerChangePasswordModal from './ManagerChangePasswordModal';
import ManagerMenuEditorModal from './ManagerMenuEditorModal';

const API_BASE_URL = import.meta.env.VITE_API_URL || (import.meta.env.DEV ? 'http://localhost:8080/api' : '/api');

const TERMINAL_ORDER_STATUSES = new Set(['COMPLETE', 'CANCELLED']);
const LOW_STOCK_THRESHOLD = 2;

const ORDER_SSE_EVENTS = [
    'order-created',
    'order-preparing',
    'order-ready',
    'order-delivered',
    'order-cancelled',
    'order-complete',
];
const ALERT_SSE_EVENTS = ['alert-created', 'alert-resolved'];

function formatMoneyFromPence(pence) {
    if (pence == null || Number.isNaN(Number(pence))) return '—';
    const n = Number(pence) / 100;
    return `£${n.toFixed(2)}`;
}

function orderLineCount(order) {
    const items = order?.items;
    if (!Array.isArray(items)) return 0;
    return items.reduce((sum, row) => {
        const q = row?.quanity ?? row?.quantity ?? 0;
        return sum + Number(q);
    }, 0);
}

function customerLabel(order) {
    return order?.customer?.email || order?.customer?.name || '—';
}

function buildTableOverview(orders, openAlerts) {
    const activeOrders = orders.filter((o) => o?.status && !TERMINAL_ORDER_STATUSES.has(o.status));
    const byTable = new Map();

    const ensure = (key) => {
        if (!byTable.has(key)) {
            byTable.set(key, {
                tableKey: key,
                tableNumber: key === '—' ? null : key,
                orders: [],
                alerts: [],
            });
        }
        return byTable.get(key);
    };

    for (const o of activeOrders) {
        const raw = o.tableNumber;
        const key = raw != null && raw !== '' ? String(raw) : '—';
        ensure(key).orders.push(o);
    }
    for (const a of openAlerts) {
        const raw = a.tableNumber;
        const key = raw != null && raw !== '' ? String(raw) : '—';
        ensure(key).alerts.push(a);
    }

    return Array.from(byTable.values()).sort((a, b) => {
        const na = Number(a.tableNumber);
        const nb = Number(b.tableNumber);
        if (Number.isFinite(na) && Number.isFinite(nb)) return na - nb;
        return String(a.tableKey).localeCompare(String(b.tableKey));
    });
}

function mapStaffDtoToRow(dto, salesByStaffId) {
    const rawRole = Array.isArray(dto.roles) && dto.roles.length > 0 ? dto.roles[0] : '';
    const role = String(rawRole).replace(/^ROLE_/, '') || '';
    const sid = dto.id;
    const sales = sid != null && salesByStaffId ? salesByStaffId.get(sid) : null;
    return {
        id: sid,
        name: dto.name || '',
        email: dto.email || '',
        role,
        completedOrderCount: sales?.completedOrderCount ?? 0,
        totalSalesPence: sales?.totalSalesPence ?? 0,
    };
}

function isWaiterRoleForSales(role) {
    return String(role || '').toUpperCase() === 'WAITER';
}

function mapCustomerDtoToRow(dto) {
    const rawRole = Array.isArray(dto.roles) && dto.roles.length > 0 ? dto.roles[0] : 'ROLE_CUSTOMER';
    const role = String(rawRole).replace(/^ROLE_/, '') || 'CUSTOMER';
    return {
        id: dto.id,
        name: dto.name || '',
        email: dto.email || '',
        role,
    };
}

function ManagerDashboard() {
    const navigate = useNavigate();
    const [managerName, setManagerName] = useState(() => sessionStorage.getItem('userName') || 'Manager');
    const [managerUserId] = useState(() => {
        const raw = sessionStorage.getItem('userId');
        if (raw == null || raw === '') return null;
        const n = Number(raw);
        return Number.isFinite(n) ? n : null;
    });
    const [managerEmail] = useState(() => sessionStorage.getItem('email') || '');
    const [isProfileOpen, setIsProfileOpen] = useState(false);
    const [isProfileSettingsOpen, setIsProfileSettingsOpen] = useState(false);
    const [isChangePasswordOpen, setIsChangePasswordOpen] = useState(false);

    const [employees, setEmployees] = useState([]);
    const [customers, setCustomers] = useState([]);
    const [staffLoading, setStaffLoading] = useState(true);
    const [customerLoading, setCustomerLoading] = useState(true);
    const [staffLoadError, setStaffLoadError] = useState('');
    const [customerLoadError, setCustomerLoadError] = useState('');

    const [isCreateAccountOpen, setIsCreateAccountOpen] = useState(false);
    const [createAccountRole, setCreateAccountRole] = useState(null);
    const [isCreatingAccount, setIsCreatingAccount] = useState(false);
    const [accountError, setAccountError] = useState('');
    const [accountForm, setAccountForm] = useState({
        name: '',
        email: '',
        password: '',
    });

    const [liveOrders, setLiveOrders] = useState([]);
    const [liveAlerts, setLiveAlerts] = useState([]);
    const [menuStock, setMenuStock] = useState([]);
    const [liveLoading, setLiveLoading] = useState(true);
    const [liveError, setLiveError] = useState('');
    const [liveClock, setLiveClock] = useState('');
    const [liveConnection, setLiveConnection] = useState('connecting');
    const [lastLiveRefresh, setLastLiveRefresh] = useState(null);
    const liveFetchRef = useRef(null);
    const [liveOpsTab, setLiveOpsTab] = useState('overview');
    const [isMenuEditorOpen, setIsMenuEditorOpen] = useState(false);

    const tableOverviewRows = useMemo(
        () => buildTableOverview(liveOrders, liveAlerts),
        [liveOrders, liveAlerts],
    );

    const fetchStaffList = useCallback(async () => {
        const token = sessionStorage.getItem('token');
        if (!token) {
            setEmployees([]);
            logout();
            setStaffLoading(false);
            return;
        }
        setStaffLoading(true);
        setStaffLoadError('');
        try {
            const headers = { Authorization: `Bearer ${token}` };
            const [staffRes, salesRes] = await Promise.all([
                fetch(`${API_BASE_URL}/user/staff`, { headers }),
                fetch(`${API_BASE_URL}/user/staff/sales-summary`, { headers }),
            ]);
            if (staffRes.status === 401 || staffRes.status === 403) {
                setStaffLoadError('Session expired or not authorized.');
                setEmployees([]);
                return;
            }
            if (!staffRes.ok) {
                setStaffLoadError('Could not load employees.');
                return;
            }
            const data = await staffRes.json();
            let salesByStaffId = new Map();
            if (salesRes.ok) {
                const salesRows = await salesRes.json();
                if (Array.isArray(salesRows)) {
                    salesByStaffId = new Map(
                        salesRows.map((r) => [r.staffId, r]),
                    );
                }
            }
            setEmployees(
                Array.isArray(data) ? data.map((dto) => mapStaffDtoToRow(dto, salesByStaffId)) : [],
            );
        } catch {
            setStaffLoadError('Could not connect to backend.');
        } finally {
            setStaffLoading(false);
        }
    }, []);

    const fetchCustomerList = useCallback(async () => {
        const token = sessionStorage.getItem('token');
        if (!token) {
            setCustomers([]);
            setCustomerLoadError('Please log in again.');
            setCustomerLoading(false);
            return;
        }
        setCustomerLoading(true);
        setCustomerLoadError('');
        try {
            const response = await fetch(`${API_BASE_URL}/user/customers`, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });
            if (response.status === 401 || response.status === 403) {
                setCustomerLoadError('Session expired or not authorized.');
                setCustomers([]);
                return;
            }
            if (!response.ok) {
                setCustomerLoadError('Could not load customers.');
                return;
            }
            const data = await response.json();
            setCustomers(Array.isArray(data) ? data.map(mapCustomerDtoToRow) : []);
        } catch {
            setCustomerLoadError('Could not connect to backend.');
        } finally {
            setCustomerLoading(false);
        }
    }, []);

    const fetchAccountData = useCallback(async () => {
        await Promise.all([fetchStaffList(), fetchCustomerList()]);
    }, [fetchStaffList, fetchCustomerList]);

    useEffect(() => {
        fetchAccountData();
    }, [fetchAccountData]);

    const logout = () => {
        setIsProfileOpen(false);
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('userName');
        sessionStorage.removeItem('userId');
        sessionStorage.removeItem('email');
        navigate('/manager-login');
    }

    const fetchLiveSnapshot = useCallback(async () => {
        const token = sessionStorage.getItem('token');
        if (!token) {
            setLiveOrders([]);
            setLiveAlerts([]);
            setMenuStock([]);
            setLiveError('Please log in again.');
            setLiveLoading(false);
            return;
        }
        const headers = {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'application/json',
        };
        try {
            setLiveError('');
            const [orderRes, alertRes, menuRes] = await Promise.all([
                fetch(`${API_BASE_URL}/order`, { headers, cache: 'no-store' }),
                fetch(`${API_BASE_URL}/alerts/open`, { headers, cache: 'no-store' }),
                fetch(`${API_BASE_URL}/menu-item`, { cache: 'no-store' }),
            ]);

            if (orderRes.status === 401 || orderRes.status === 403) {
                setLiveError('Session expired or not authorized to view orders.');
                setLiveOrders([]);
            } else if (orderRes.ok) {
                const data = await orderRes.json();
                setLiveOrders(Array.isArray(data) ? data : []);
            } else {
                setLiveError('Could not load orders.');
            }

            if (alertRes.ok) {
                const data = await alertRes.json();
                setLiveAlerts(Array.isArray(data) ? data : []);
            } else if (alertRes.status !== 401 && alertRes.status !== 403) {
                setLiveError('Could not load service requests.');
            }

            if (menuRes.ok) {
                const data = await menuRes.json();
                setMenuStock(Array.isArray(data) ? data : []);
            }

            setLastLiveRefresh(new Date());
        } catch {
            setLiveError('Could not connect to backend for live data.');
        } finally {
            setLiveLoading(false);
        }
    }, []);

    liveFetchRef.current = fetchLiveSnapshot;

    useEffect(() => {
        const tick = () => {
            setLiveClock(new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' }));
        };
        tick();
        const t = setInterval(tick, 1000);
        return () => clearInterval(t);
    }, []);

    useEffect(() => {
        fetchLiveSnapshot();
        const id = setInterval(() => liveFetchRef.current?.(), 5000);
        return () => clearInterval(id);
    }, [fetchLiveSnapshot]);

    useEffect(() => {
        const token = sessionStorage.getItem('token');
        if (!token || !API_BASE_URL) {
            setLiveConnection('polling');
            return undefined;
        }

        let source;
        let sawOpen = false;
        const refresh = () => {
            liveFetchRef.current?.();
        };

        try {
            const url = `${API_BASE_URL}/notifications/subscribe/admin?token=${encodeURIComponent(token)}`;
            source = new EventSource(url);

            const onLive = () => {
                sawOpen = true;
                setLiveConnection('live');
                refresh();
            };

            source.onopen = onLive;

            [...ORDER_SSE_EVENTS, ...ALERT_SSE_EVENTS].forEach((evt) => {
                source.addEventListener(evt, onLive);
            });

            source.onerror = () => {
                setLiveConnection(sawOpen ? 'polling' : 'polling');
            };
        } catch {
            setLiveConnection('polling');
        }

        return () => {
            if (source) source.close();
        };
    }, []);

    const handleResolveAlert = async (alertId) => {
        const token = sessionStorage.getItem('token');
        if (!token) {
            setLiveError('Please log in again.');
            return;
        }
        try {
            const response = await fetch(`${API_BASE_URL}/alerts/${alertId}/resolve`, {
                method: 'PUT',
                headers: { Authorization: `Bearer ${token}` },
            });
            if (!response.ok) {
                setLiveError('Could not resolve service request.');
                return;
            }
            await fetchLiveSnapshot();
        } catch {
            setLiveError('Could not connect to backend.');
        }
    };

    const handleBack = () => {
        logout();
    };

    const handleCreateAccount = (role) => {
        setAccountError('');
        setCreateAccountRole(role);
        setAccountForm({
            name: '',
            email: '',
            password: '',
        });
        setIsCreateAccountOpen(true);
    };

    const handleDeleteAccount = async (id) => {
        if (!window.confirm('Delete this account? This cannot be undone.')) {
            return;
        }
        const token = sessionStorage.getItem('token');
        if (!token) {
            setStaffLoadError('Your session expired. Please log in again.');
            return;
        }
        try {
            const response = await fetch(`${API_BASE_URL}/user/${id}`, {
                method: 'DELETE',
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });
            if (!response.ok) {
                const text = await response.text().catch(() => '');
                setStaffLoadError(text || 'Failed to delete account.');
                return;
            }
            await fetchAccountData();
        } catch {
            setStaffLoadError('Could not connect to backend.');
        }
    };

    const createAccountRoleLabel = (() => {
        if (!createAccountRole) return 'Account';
        if (createAccountRole === 'admin') return 'Admin';
        if (createAccountRole === 'waiter') return 'Waiter';
        if (createAccountRole === 'kitchen') return 'Kitchen';
        if (createAccountRole === 'customer') return 'Customer';
        return 'Account';
    })();

    const isStaffRole =
        createAccountRole === 'admin'
        || createAccountRole === 'waiter'
        || createAccountRole === 'kitchen';

    const staffEndpoint = (() => {
        switch (createAccountRole) {
            case 'admin':
                return `${API_BASE_URL}/auth/register/staff/admin`;
            case 'waiter':
                return `${API_BASE_URL}/auth/register/staff/waiter`;
            case 'kitchen':
                return `${API_BASE_URL}/auth/register/staff/kitchen`;
            default:
                return null;
        }
    })();

    const customerEndpoint = `${API_BASE_URL}/auth/register/customer`;

    const handleCreateAccountSubmit = async (e) => {
        e.preventDefault();
        setAccountError('');
        setIsCreatingAccount(true);

        try {
            if (!createAccountRole) return;

            const token = sessionStorage.getItem('token');

            if (isStaffRole && !token) {
                setAccountError('Your session expired. Please log in again.');
                return;
            }

            const body = {
                name: accountForm.name,
                email: accountForm.email,
                password: accountForm.password,
            };

            const endpoint = isStaffRole ? staffEndpoint : customerEndpoint;
            const headers = {
                'Content-Type': 'application/json',
            };
            if (isStaffRole) {
                headers.Authorization = `Bearer ${token}`;
            }

            const response = await fetch(endpoint, {
                method: 'POST',
                headers,
                body: JSON.stringify(body),
            });

            if (!response.ok) {
                let message = 'Failed to create account.';
                try {
                    const data = await response.json();
                    if (data.fieldErrors) {
                        const firstField = Object.keys(data.fieldErrors)[0];
                        const firstError = data.fieldErrors[firstField];
                        if (firstError) message = firstError;
                    } else if (data.error) {
                        message = data.error;
                    }
                } catch (e) { }
                setAccountError(message);
                return;
            }

            setIsCreateAccountOpen(false);
            if (isStaffRole) {
                await fetchStaffList();
            } else {
                await fetchCustomerList();
            }
        } catch {
            setAccountError('Could not connect to backend.');
        } finally {
            setIsCreatingAccount(false);
        }
    };

    return (
        <div className="manager-dashboard-container">
            <header className="manager-dashboard-header">
                <div className="manager-header-left">
                    <img src={`${import.meta.env.BASE_URL}yumlogo.png`} alt="YUM Logo" className="manager-dashboard-restaurant-logo" />
                    <button className="manager-back-btn" onClick={handleBack} aria-label="Go back">←</button>
                </div>
                <div className="manager-header-center">
                    <span className="manager-welcome-text">Welcome, {managerName}</span>
                    <h1 className="manager-dashboard-page-title">Manager Dashboard</h1>
                </div>
                <div className="manager-header-right">
                    <button className="manager-profile-btn" onClick={() => setIsProfileOpen(true)} aria-label="Profile">👤</button>
                </div>
            </header>

            <main className="manager-dashboard-main">
                <section className="manager-accounts-section">
                    <h2>Accounts</h2>
                    <p className="manager-section-desc">Create or remove staff and customer accounts.</p>
                    <div className="manager-accounts-actions">
                        <h3>Create account</h3>
                        <div className="manager-create-buttons">
                            <button type="button" className="manager-action-btn" onClick={() => handleCreateAccount('admin')}>
                                Create Admin
                            </button>
                            <button type="button" className="manager-action-btn" onClick={() => handleCreateAccount('waiter')}>
                                Create Waiter
                            </button>
                            <button type="button" className="manager-action-btn" onClick={() => handleCreateAccount('kitchen')}>
                                Create Kitchen
                            </button>
                            <button type="button" className="manager-action-btn" onClick={() => handleCreateAccount('customer')}>
                                Create Customer
                            </button>
                        </div>
                        <h3 className="manager-accounts-menu-heading">Menu</h3>
                        <button
                            type="button"
                            className="manager-action-btn"
                            onClick={() => setIsMenuEditorOpen(true)}
                        >
                            Edit menu
                        </button>
                    </div>
                </section>

                <div className="manager-right-column">
                <section className="manager-live-ops-section">
                    <h2>Live operations</h2>
                    <div className="manager-live-top">
                        <div className="manager-live-meta" aria-live="polite">
                            <span className="manager-live-meta-item">
                                <span className="manager-live-meta-label">Current time</span>
                                <span className="manager-live-clock">{liveClock}</span>
                            </span>
                            <span className="manager-live-meta-item">
                                <span className="manager-live-meta-label">Last updated</span>
                                <span className="manager-live-last">
                                    {lastLiveRefresh
                                        ? lastLiveRefresh.toLocaleTimeString([], {
                                              hour: '2-digit',
                                              minute: '2-digit',
                                              second: '2-digit',
                                          })
                                        : '—'}
                                </span>
                            </span>
                            <button
                                type="button"
                                className="manager-live-tab manager-live-meta-refresh"
                                onClick={() => {
                                    void fetchLiveSnapshot();
                                }}
                            >
                                Refresh now
                            </button>
                            {liveConnection === 'live' ? (
                                <span
                                    className="manager-live-pill manager-live-pill--live"
                                    title="The server pushes updates when orders or requests change."
                                >
                                    Live
                                </span>
                            ) : null}
                        </div>
                        <p className="manager-live-hint">
                            Updates every 5 seconds — use Refresh now to reload immediately.
                        </p>
                    </div>
                    <div
                        className="manager-live-tabs"
                        role="tablist"
                        aria-label="Live operations views"
                    >
                        <button
                            type="button"
                            role="tab"
                            aria-selected={liveOpsTab === 'overview'}
                            className={`manager-live-tab${liveOpsTab === 'overview' ? ' manager-live-tab--active' : ''}`}
                            onClick={() => setLiveOpsTab('overview')}
                        >
                            Tables
                            <span className="manager-live-tab-count">{tableOverviewRows.length}</span>
                        </button>
                        <button
                            type="button"
                            role="tab"
                            aria-selected={liveOpsTab === 'orders'}
                            className={`manager-live-tab${liveOpsTab === 'orders' ? ' manager-live-tab--active' : ''}`}
                            onClick={() => setLiveOpsTab('orders')}
                        >
                            Orders
                            <span className="manager-live-tab-count">{liveOrders.length}</span>
                        </button>
                        <button
                            type="button"
                            role="tab"
                            aria-selected={liveOpsTab === 'alerts'}
                            className={`manager-live-tab${liveOpsTab === 'alerts' ? ' manager-live-tab--active' : ''}`}
                            onClick={() => setLiveOpsTab('alerts')}
                        >
                            Requests
                            <span className="manager-live-tab-count">{liveAlerts.length}</span>
                        </button>
                        <button
                            type="button"
                            role="tab"
                            aria-selected={liveOpsTab === 'stock'}
                            className={`manager-live-tab${liveOpsTab === 'stock' ? ' manager-live-tab--active' : ''}`}
                            onClick={() => setLiveOpsTab('stock')}
                        >
                            Stock
                            <span className="manager-live-tab-count">{menuStock.length}</span>
                        </button>
                    </div>
                    {liveError ? (
                        <p className="manager-staff-error" role="alert">{liveError}</p>
                    ) : null}

                    <div className="manager-live-ops-body">
                        {liveOpsTab === 'overview' ? (
                            <div
                                className="manager-live-tab-panel"
                                role="tabpanel"
                                aria-label="By table"
                            >
                                <div className="manager-live-tab-scroll">
                                    <div className="manager-table-tiles manager-table-tiles--compact">
                                        {liveLoading && liveOrders.length === 0 && liveAlerts.length === 0 ? (
                                            <p className="manager-live-empty">Loading…</p>
                                        ) : null}
                                        {!liveLoading && tableOverviewRows.length === 0 ? (
                                            <p className="manager-live-empty">No active tables.</p>
                                        ) : null}
                                        {tableOverviewRows.map((row) => (
                                            <div key={row.tableKey} className="manager-table-tile">
                                                <div className="manager-table-tile-head">
                                                    Table {row.tableNumber ?? '—'}
                                                </div>
                                                <ul className="manager-table-tile-list">
                                                    <li>
                                                        <span className="manager-tile-label">Orders</span>
                                                        {row.orders.length === 0
                                                            ? ' —'
                                                            : ` ${row.orders.map((o) => `#${o.id} ${o.status}`).join(', ')}`}
                                                    </li>
                                                    <li>
                                                        <span className="manager-tile-label">Requests</span>
                                                        {row.alerts.length === 0
                                                            ? ' —'
                                                            : ` ${row.alerts.map((a) => `#${a.id}${a.description ? ` · ${a.description}` : ''}`).join('; ')}`}
                                                    </li>
                                                </ul>
                                            </div>
                                        ))}
                                    </div>
                                </div>
                            </div>
                        ) : null}

                        {liveOpsTab === 'orders' ? (
                            <div
                                className="manager-live-tab-panel"
                                role="tabpanel"
                                aria-label="All orders"
                            >
                                <div className="manager-employee-table-container manager-live-tab-table">
                                    <table className="manager-employee-table manager-employee-table--compact">
                                        <thead>
                                            <tr>
                                                <th>ID</th>
                                                <th>Table</th>
                                                <th>Status</th>
                                                <th>Customer</th>
                                                <th>Total items</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {liveLoading && liveOrders.length === 0 ? (
                                                <tr>
                                                    <td colSpan={5}>Loading…</td>
                                                </tr>
                                            ) : liveOrders.length === 0 ? (
                                                <tr>
                                                    <td colSpan={5}>No orders.</td>
                                                </tr>
                                            ) : (
                                                [...liveOrders]
                                                    .sort((a, b) => Number(b.id) - Number(a.id))
                                                    .map((o) => (
                                                        <tr key={o.id}>
                                                            <td>{o.id}</td>
                                                            <td>{o.tableNumber ?? '—'}</td>
                                                            <td>{o.status ?? '—'}</td>
                                                            <td>{customerLabel(o)}</td>
                                                            <td>{orderLineCount(o)}</td>
                                                        </tr>
                                                    ))
                                            )}
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        ) : null}

                        {liveOpsTab === 'alerts' ? (
                            <div
                                className="manager-live-tab-panel"
                                role="tabpanel"
                                aria-label="Service requests"
                            >
                                <div className="manager-employee-table-container manager-live-tab-table">
                                    <table className="manager-employee-table manager-employee-table--compact">
                                        <thead>
                                            <tr>
                                                <th>ID</th>
                                                <th>Table</th>
                                                <th>Detail</th>
                                                <th>Since</th>
                                                <th />
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {liveAlerts.length === 0 ? (
                                                <tr>
                                                    <td colSpan={5}>No open requests.</td>
                                                </tr>
                                            ) : (
                                                liveAlerts.map((a) => (
                                                    <tr key={a.id}>
                                                        <td>{a.id}</td>
                                                        <td>{a.tableNumber ?? '—'}</td>
                                                        <td>{a.description || '—'}</td>
                                                        <td>
                                                            {a.createdAt
                                                                ? new Date(a.createdAt).toLocaleTimeString([], {
                                                                    hour: '2-digit',
                                                                    minute: '2-digit',
                                                                })
                                                                : '—'}
                                                        </td>
                                                        <td>
                                                            <button
                                                                type="button"
                                                                className="manager-btn-resolve manager-btn-resolve--compact"
                                                                onClick={() => handleResolveAlert(a.id)}
                                                            >
                                                                Done
                                                            </button>
                                                        </td>
                                                    </tr>
                                                ))
                                            )}
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        ) : null}

                        {liveOpsTab === 'stock' ? (
                            <div
                                className="manager-live-tab-panel"
                                role="tabpanel"
                                aria-label="Menu stock"
                            >
                                <div className="manager-employee-table-container manager-live-tab-table">
                                    <table className="manager-employee-table manager-employee-table--compact">
                                        <thead>
                                            <tr>
                                                <th>Item</th>
                                                <th>Price</th>
                                                <th>Stock</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {menuStock.length === 0 ? (
                                                <tr>
                                                    <td colSpan={3}>No menu items.</td>
                                                </tr>
                                            ) : (
                                                [...menuStock]
                                                    .sort((a, b) => String(a.name || '').localeCompare(String(b.name || '')))
                                                    .map((item) => (
                                                        <tr key={item.id}>
                                                            <td>{item.name}</td>
                                                            <td>{formatMoneyFromPence(item.price)}</td>
                                                            <td>
                                                                <span
                                                                    className={
                                                                        Number(item.stock) <= LOW_STOCK_THRESHOLD
                                                                            ? 'manager-stock-low'
                                                                            : ''
                                                                    }
                                                                >
                                                                    {item.stock ?? '—'}
                                                                </span>
                                                                {Number(item.stock) <= LOW_STOCK_THRESHOLD ? ' ⚠' : null}
                                                            </td>
                                                        </tr>
                                                    ))
                                            )}
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        ) : null}
                    </div>
                </section>

                <div className="manager-data-sections">
                    <section className="manager-employee-section">
                        <h2>Employee data</h2>
                        {staffLoadError ? (
                            <p className="manager-staff-error" role="alert">{staffLoadError}</p>
                        ) : null}
                        <div className="manager-employee-table-container">
                            <table className="manager-employee-table">
                                <thead>
                                    <tr>
                                        <th>Name</th>
                                        <th>Email</th>
                                        <th>Role</th>
                                        <th>Complete orders</th>
                                        <th>Menu sales</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {staffLoading ? (
                                        <tr>
                                            <td colSpan={6}>Loading…</td>
                                        </tr>
                                    ) : employees.length === 0 ? (
                                        <tr>
                                            <td colSpan={6}>No staff accounts yet.</td>
                                        </tr>
                                    ) : (
                                        employees.map((emp) => (
                                            <tr key={emp.id}>
                                                <td>{emp.name}</td>
                                                <td>{emp.email}</td>
                                                <td>{emp.role}</td>
                                                <td>
                                                    {isWaiterRoleForSales(emp.role)
                                                        ? emp.completedOrderCount ?? 0
                                                        : 'N/A'}
                                                </td>
                                                <td>
                                                    {isWaiterRoleForSales(emp.role)
                                                        ? formatMoneyFromPence(emp.totalSalesPence)
                                                        : 'N/A'}
                                                </td>
                                                <td>
                                                    <button
                                                        type="button"
                                                        className="manager-btn-delete"
                                                        onClick={() => handleDeleteAccount(emp.id)}
                                                    >
                                                        Delete
                                                    </button>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </section>

                    <section className="manager-employee-section manager-customer-section">
                        <h2>Customer data</h2>
                        {customerLoadError ? (
                            <p className="manager-staff-error" role="alert">{customerLoadError}</p>
                        ) : null}
                        <div className="manager-employee-table-container">
                            <table className="manager-employee-table">
                                <thead>
                                    <tr>
                                        <th>Name</th>
                                        <th>Email</th>
                                        <th>Role</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {customerLoading ? (
                                        <tr>
                                            <td colSpan={4}>Loading…</td>
                                        </tr>
                                    ) : customers.length === 0 ? (
                                        <tr>
                                            <td colSpan={4}>No customer accounts yet.</td>
                                        </tr>
                                    ) : (
                                        customers.map((cust) => (
                                            <tr key={cust.id}>
                                                <td>{cust.name}</td>
                                                <td>{cust.email}</td>
                                                <td>{cust.role}</td>
                                                <td>
                                                    <button
                                                        type="button"
                                                        className="manager-btn-delete"
                                                        onClick={() => handleDeleteAccount(cust.id)}
                                                    >
                                                        Delete
                                                    </button>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </section>
                </div>
                </div>
            </main>

            {isCreateAccountOpen && (
                <div
                    className="manager-account-modal-overlay"
                    onClick={() => setIsCreateAccountOpen(false)}
                >
                    <div
                        className="manager-account-modal-container"
                        onClick={(e) => e.stopPropagation()}
                    >
                        <header className="manager-account-modal-header">
                            <h2 className="manager-account-modal-title">
                                Create {createAccountRoleLabel} account
                            </h2>
                            <button
                                type="button"
                                className="manager-account-modal-close-btn"
                                onClick={() => setIsCreateAccountOpen(false)}
                                aria-label="Close"
                            >
                                ×
                            </button>
                        </header>

                        <form className="manager-account-modal-form" onSubmit={handleCreateAccountSubmit}>
                            <div className="manager-account-form-group">
                                <label htmlFor="accountName">Name:</label>
                                <input
                                    id="accountName"
                                    type="text"
                                    value={accountForm.name}
                                    onChange={(e) => setAccountForm((p) => ({ ...p, name: e.target.value }))}
                                    required
                                />
                            </div>

                            <div className="manager-account-form-group">
                                <label htmlFor="accountEmail">Email:</label>
                                <input
                                    id="accountEmail"
                                    type="email"
                                    value={accountForm.email}
                                    onChange={(e) => setAccountForm((p) => ({ ...p, email: e.target.value }))}
                                    required
                                />
                            </div>

                            <div className="manager-account-form-group">
                                <label htmlFor="accountPassword">Password:</label>
                                <input
                                    id="accountPassword"
                                    type="password"
                                    value={accountForm.password}
                                    onChange={(e) => setAccountForm((p) => ({ ...p, password: e.target.value }))}
                                    required
                                />
                            </div>

                            {accountError ? (
                                <p className="manager-account-modal-error">{accountError}</p>
                            ) : null}

                            <div className="manager-account-modal-actions">
                                <button type="submit" className="manager-account-btn-primary" disabled={isCreatingAccount}>
                                    {isCreatingAccount ? 'Creating...' : 'Create'}
                                </button>
                                <button
                                    type="button"
                                    className="manager-account-btn-secondary"
                                    onClick={() => setIsCreateAccountOpen(false)}
                                >
                                    Cancel
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            <ProfileModal
                isOpen={isProfileOpen}
                onClose={() => setIsProfileOpen(false)}
                user={{ name: managerName, role: 'Manager / Admin Account' }}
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
                userId={managerUserId}
                initialName={managerName}
                initialEmail={managerEmail}
                onSaved={(newName) => {
                    setManagerName(newName);
                    sessionStorage.setItem('userName', newName);
                }}
            />

            <ManagerChangePasswordModal
                isOpen={isChangePasswordOpen}
                onClose={() => setIsChangePasswordOpen(false)}
                apiBaseUrl={API_BASE_URL}
                userId={managerUserId}
            />

            <ManagerMenuEditorModal
                isOpen={isMenuEditorOpen}
                onClose={() => setIsMenuEditorOpen(false)}
                apiBaseUrl={API_BASE_URL}
                onMenuChanged={fetchLiveSnapshot}
            />
        </div>
    );
}

export default ManagerDashboard;
