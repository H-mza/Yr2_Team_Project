import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import './ManagerDashboard.css';
import ProfileModal from './ProfileModal';
import ManagerProfileSettingsModal from './ManagerProfileSettingsModal';
import ManagerChangePasswordModal from './ManagerChangePasswordModal';

const API_BASE_URL = 'http://localhost:8080';

function mapStaffDtoToRow(dto) {
    const rawRole = Array.isArray(dto.roles) && dto.roles.length > 0 ? dto.roles[0] : '';
    const role = String(rawRole).replace(/^ROLE_/, '') || '';
    return {
        id: dto.id,
        name: dto.name || '',
        email: dto.email || '',
        role,
    };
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
    const [managerName, setManagerName] = useState(() => sessionStorage.getItem('managerName') || 'Manager');
    const [managerUserId] = useState(() => {
        const raw = sessionStorage.getItem('managerUserId');
        if (raw == null || raw === '') return null;
        const n = Number(raw);
        return Number.isFinite(n) ? n : null;
    });
    const [managerEmail] = useState(() => sessionStorage.getItem('managerEmail') || '');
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

    const fetchStaffList = useCallback(async () => {
        const token = sessionStorage.getItem('managerToken');
        if (!token) {
            setEmployees([]);
            setStaffLoadError('Please log in again.');
            setStaffLoading(false);
            return;
        }
        setStaffLoading(true);
        setStaffLoadError('');
        try {
            const response = await fetch(`${API_BASE_URL}/user/staff`, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });
            if (response.status === 401 || response.status === 403) {
                setStaffLoadError('Session expired or not authorized.');
                setEmployees([]);
                return;
            }
            if (!response.ok) {
                setStaffLoadError('Could not load employees.');
                return;
            }
            const data = await response.json();
            setEmployees(Array.isArray(data) ? data.map(mapStaffDtoToRow) : []);
        } catch {
            setStaffLoadError('Could not connect to backend.');
        } finally {
            setStaffLoading(false);
        }
    }, []);

    const fetchCustomerList = useCallback(async () => {
        const token = sessionStorage.getItem('managerToken');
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
        sessionStorage.removeItem('managerToken');
        sessionStorage.removeItem('managerName');
        sessionStorage.removeItem('managerUserId');
        sessionStorage.removeItem('managerEmail');
        navigate('/manager-login');
    }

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
        const token = sessionStorage.getItem('managerToken');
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

            const token = sessionStorage.getItem('managerToken');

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
                    </div>
                </section>

                <div className="manager-data-sections">
                    <section className="manager-employee-section">
                        <h2>Employee data</h2>
                        <p className="manager-section-desc">Staff accounts in the system.</p>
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
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {staffLoading ? (
                                        <tr>
                                            <td colSpan={4}>Loading…</td>
                                        </tr>
                                    ) : employees.length === 0 ? (
                                        <tr>
                                            <td colSpan={4}>No staff accounts yet.</td>
                                        </tr>
                                    ) : (
                                        employees.map((emp) => (
                                            <tr key={emp.id}>
                                                <td>{emp.name}</td>
                                                <td>{emp.email}</td>
                                                <td>{emp.role}</td>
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
                        <p className="manager-section-desc">Customer accounts in the system.</p>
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
                    sessionStorage.setItem('managerName', newName);
                }}
            />

            <ManagerChangePasswordModal
                isOpen={isChangePasswordOpen}
                onClose={() => setIsChangePasswordOpen(false)}
                apiBaseUrl={API_BASE_URL}
                userId={managerUserId}
            />
        </div>
    );
}

export default ManagerDashboard;
