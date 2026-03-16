import React from 'react';
import './ConfirmOrderModal.css';

function ConfirmOrderModal({ isOpen, onClose, onConfirm, order }) {
    if (!isOpen) return null;

    return (
        <div className="ready-modal-overlay" onClick={onClose}>
            <div className="ready-modal" onClick={(event) => event.stopPropagation()}>
                <h2>Mark Order Ready?</h2>
                <p>
                    Are you sure you want to mark this order as ready and notify the waiter staff?
                </p>
                {order ? (
                    <p className="ready-modal-order-meta">
                        Table #{order.table} · Order [{order.id}]
                    </p>
                ) : null}

                <div className="ready-modal-actions">
                    <button type="button" className="ready-modal-btn secondary" onClick={onClose}>
                        Cancel
                    </button>
                    <button type="button" className="ready-modal-btn primary" onClick={onConfirm}>
                        Yes, Mark Ready
                    </button>
                </div>
            </div>
        </div>
    );
}

export default ConfirmOrderModal;

