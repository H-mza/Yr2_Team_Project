import React, { useEffect, useState } from 'react';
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

    useEffect(() => {
        if (initialMenu && initialMenu.length > 0) {
            setMenuData(initialMenu);
        }
    }, [initialMenu]);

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
        if (status === 'available') return 'menu-availability-status-available';
        if (status === 'unavailable') return 'menu-availability-status-unavailable';
        return 'menu-availability-status-unknown';
    };

    return (
        <div className="menu-availability-overlay" onClick={onClose}>
            <div className="menu-availability-container" onClick={(e) => e.stopPropagation()}>

                <header className="menu-availability-header">
                    <h2>Update Menu Availability</h2>
                    <div className="menu-availability-header-actions">
                        <button className="menu-availability-btn-primary" onClick={handleSave}>
                            Save Changes
                        </button>
                        <button className="menu-availability-btn-secondary" onClick={onClose}>
                            Close
                        </button>
                    </div>
                </header>

                <div className="menu-availability-body">
                    <table className="menu-availability-table">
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
                                    <tr className="menu-availability-category-row">
                                        <td colSpan={3}>{category.category}</td>
                                    </tr>
                                    {category.items.map((item) => (
                                        <tr key={item.id} className="menu-availability-item-row">
                                            <td className="menu-availability-item-name">{item.name}</td>
                                            <td className={`menu-availability-item-status ${getStatusClass(item.status)}`}>
                                                {getStatusLabel(item.status)}
                                            </td>
                                            <td className="menu-availability-update-cell">
                                                <div className="menu-availability-update-buttons">
                                                    <button
                                                        className={`menu-availability-btn-available${item.status === 'available' ? ' menu-availability-btn-active' : ''}`}
                                                        onClick={() => handleStatusChange(item.id, 'available')}
                                                    >
                                                        Available
                                                    </button>
                                                    <button
                                                        className={`menu-availability-btn-unavailable${item.status === 'unavailable' ? ' menu-availability-btn-active' : ''}`}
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
