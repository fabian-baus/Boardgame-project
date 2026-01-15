import React from 'react';
import './PagePanel.css';

function PagePanel({ title, subtitle, children, className = '', centered = false }) {
    return (
        <div className={`page-panel ${centered ? 'centered' : ''} ${className}`}>
            {(title || subtitle) && (
                <div className="page-panel-header">
                    {title && <h1 className="page-panel-title">{title}</h1>}
                    {subtitle && <p className="page-panel-subtitle">{subtitle}</p>}
                </div>
            )}
            <div className="page-panel-content">
                {children}
            </div>
        </div>
    );
}

export default PagePanel;
