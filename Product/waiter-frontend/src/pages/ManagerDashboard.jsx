import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './ManagerDashboard.css';
import ProfileModal from './ProfileModal';

function ManagerDashboard() {
    const navigate = useNavigate();
    const [managerName] = useState('Manager'); // TODO: Get from auth context
    const [isProfileOpen, setIsProfileOpen] = useState(false);

    // Placeholder employee data - TODO: Replace with API call
    const employees = [
        { id: 1, name: 'Admin Name', email: 'admin@example.com', role: 'Admin', onShift: false },
        { id: 2, name: 'Waiter Name', email: 'waiter@example.com', role: 'Waiter', onShift: true },
        { id: 3, name: 'Kitchen Name', email: 'kitchen@example.com', role: 'Kitchen', onShift: true },
    ];

    const handleBack = () => {
        navigate(-1);
    };

    const handleCreateAccount = (role) => {
        // TODO: Open create-account modal for role (admin, waiter, kitchen, customer)
        console.log('Create account:', role);
    };

    const handleDeleteAccount = (id) => {
        // TODO: Confirm and call delete API
        console.log('Delete account:', id);
    };

    return (
        <div className="manager-dashboard-container">
            <header className="manager-dashboard-header">
                <div className="manager-header-left">
                    <img src="/yumlogo.png" alt="YUM Logo" className="manager-dashboard-restaurant-logo" />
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
                            <button className="manager-action-btn" onClick={() => handleCreateAccount('admin')}>
                                Create Admin
                            </button>
                            <button className="manager-action-btn" onClick={() => handleCreateAccount('waiter')}>
                                Create Waiter
                            </button>
                            <button className="manager-action-btn" onClick={() => handleCreateAccount('kitchen')}>
                                Create Kitchen
                            </button>
                            <button className="manager-action-btn" onClick={() => handleCreateAccount('customer')}>
                                Create Customer
                            </button>
                        </div>
                        <h3 className="manager-delete-heading">Delete account</h3>
                        <p className="manager-section-desc">Use the table in Employee data below to remove an account. (TODO: wire to backend)</p>
                    </div>
                </section>

                <section className="manager-employee-section">
                    <h2>Employee data</h2>
                    <div className="manager-employee-table-container">
                        <table className="manager-employee-table">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>On shift</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                {employees.map((emp) => (
                                    <tr key={emp.id}>
                                        <td>{emp.name}</td>
                                        <td>{emp.email}</td>
                                        <td>{emp.role}</td>
                                        <td>{emp.onShift ? 'Yes' : 'No'}</td>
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
                                ))}
                            </tbody>
                        </table>
                    </div>
                </section>
            </main>

            <ProfileModal
                isOpen={isProfileOpen}
                onClose={() => setIsProfileOpen(false)}
                user={{ name: managerName, role: 'Manager / Admin Account' }}
                onLogout={() => {
                    setIsProfileOpen(false);
                    navigate('/manager-login');
                }}
            />
        </div>
    );
}

export default ManagerDashboard;
