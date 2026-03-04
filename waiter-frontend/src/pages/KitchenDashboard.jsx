import React, { useState } from 'react';

function KitchenDashboard() {
    const [kitchenName] = useState('Kitchen Staff Name');
    const [liveTime] = useState('00:00');

    return (
        <div className="kitchen-dashboard-container">
            <header className="kitchen-dashboard-header">
                <div className="kitchen-header-top-row">
                    <img src="/yumlogo.png" alt="YUM Logo" className="kitchen-restaurant-brand-logo" />
                    <span className="kitchen-welcome-text">Welcome, ({kitchenName})</span>
                    <button className="kitchen-profile-btn" aria-label="Open profile">👤</button>
                </div>

                <div className="kitchen-header-title-row">
                    <button className="kitchen-back-btn" aria-label="Go back">←</button>
                    <h1 className="kitchen-page-title">Kitchen Dashboard</h1>
                    <span className="kitchen-live-time">[{liveTime}]</span>
                </div>
            </header>

            <main className="kitchen-board">
                <section className="kitchen-status-column">
                    <h2>New Orders</h2>
                    <article className="kitchen-order-card">
                        <p>Placeholder New Order Card</p>
                    </article>
                </section>

                <section className="kitchen-status-column">
                    <h2>Preparing</h2>
                    <article className="kitchen-order-card">
                        <p>Placeholder Preparing Card</p>
                    </article>
                </section>

                <section className="kitchen-status-column">
                    <h2>Ready</h2>
                    <article className="kitchen-order-card">
                        <p>Placeholder Ready Card</p>
                    </article>
                </section>
            </main>
        </div>
    );
}

export default KitchenDashboard;