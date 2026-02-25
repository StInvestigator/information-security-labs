import React from 'react';
import { Link } from 'react-router-dom';

export default function LabCard({ lab, enabled, description }) {
    return (
        <div className="card card-custom h-100 text-light">
            <div className="card-body d-flex flex-column">
                <div className="d-flex justify-content-between align-items-start mb-2">
                    <h5 className="card-title mb-0">Lab {lab}</h5>
                    <span className={"badge rounded-pill muted " + (enabled?"text-bg-success":"text-bg-secondary")}>{enabled ? "Ready" : "Soon"}</span>
                </div>
                <p className="card-text muted mb-3">{description}</p>

                <div className="mt-auto d-flex gap-2 mx-auto">
                    <Link to={`/lab${lab}`} className={`btn ${enabled ? "btn-primary" : "btn-outline-secondary"} btn-sm`}>Open</Link>
                </div>
            </div>
        </div>
    );
}