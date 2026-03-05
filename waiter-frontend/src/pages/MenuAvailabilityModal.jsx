import React, { useState } from 'react';
import './MenuAvailabilityModal.css';

const DEFAULT_MENU = [
    {
        category: 'Mains',
        items: [
            { id: 1, name: 'Chicken Taco', status: 'available' },
            { id: 2, name: 'Item', status: null },
            { id: 3, name: 'Item', status: null },
        ],
    },
    {
        category: 'Drinks',
        items: [
            { id: 4, name: 'Water', status: 'unavailable' },
            { id: 5, name: 'Item', status: null },
            { id: 6, name: 'Item', status: null },
        ],
    },
    {
        category: 'Desserts',
        items: [
            { id: 7, name: 'Ice Cream', status: 'available' },
            { id: 8, name: 'Item', status: null },
            { id: 9, name: 'Item', status: null },
        ],
    },
];

function MenuAvailabilityModal({ isOpen, onClose, menu: initialMenu, onSave }) {
    const [menuData, setMenuData] = useState(
        initialMenu && initialMenu.length > 0 ? initialMenu : DEFAULT_MENU
    );

    if (!isOpen) return null;

    const handleStatusChange = (itemId, newStatus) => {
        setMenuData((prev) =>
            prev.map((category) => ({
                ...category,
                items: category.items.map((item) =>
                    item.id === itemId ? { ...item, status: newStatus } : item
                ),
            }))
        );
    };

    const handleSave = () => {
        if (onSave) onSave(menuData);
        else console.log('Saving menu availability:', menuData);
        onClose();
    };

    const getStatusLabel = (status) => {
        if (status === 'available') return 'Available';
        if (status === 'unavailable') return 'Unavailable';
        return 'Current Status';
    };

    const getStatusClass = (status) => {
        if (status === 'available') return 'available';
        if (status === 'unavailable') return 'unavailable';
        return 'unknown';
    };

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div className="modal-container" onClick={(e) => e.stopPropagation()}>

                <header className="modal-header">
                    <h2>Update Menu Availability</h2>
                    <div className="modal-header-actions">
                        <button className="btn-primary" onClick={handleSave}>
                            Save Changes
                        </button>
                        <button className="btn-secondary" onClick={onClose}>
                            Close
                        </button>
                    </div>
                </header>

                <div className="modal-body">
                    <table className="availability-table">
                        <thead>
                            <tr>
                                <th>Item</th>
                                <th>Availability Status</th>
                                <th>Update</th>
                            </tr>
                        </thead>
                        <tbody>
                            {menuData.map((category) => (
                                <React.Fragment key={category.category}>
                                    <tr className="category-row">
                                        <td colSpan={3}>{category.category}</td>
                                    </tr>
                                    {category.items.map((item) => (
                                        <tr key={item.id} className="item-row">
                                            <td className="item-name">{item.name}</td>
                                            <td className={`item-status ${getStatusClass(item.status)}`}>
                                                {getStatusLabel(item.status)}
                                            </td>
                                            <td className="update-cell">
                                                <div className="update-buttons">
                                                    <button
                                                        className={`btn-available${item.status === 'available' ? ' active' : ''}`}
                                                        onClick={() => handleStatusChange(item.id, 'available')}
                                                    >
                                                        Available
                                                    </button>
                                                    <button
                                                        className={`btn-unavailable${item.status === 'unavailable' ? ' active' : ''}`}
                                                        onClick={() => handleStatusChange(item.id, 'unavailable')}
                                                    >
                                                        Unavailable
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </React.Fragment>
                            ))}
                        </tbody>
                    </table>
                </div>

            </div>
        </div>
    );
}

export default MenuAvailabilityModal;
