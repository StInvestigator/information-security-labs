import React from 'react';
import { Link } from 'react-router-dom';

export default function ComingSoon({ lab }) {
    return (
        <div className="card card-custom p-4 text-light">
            <h2>Lab {lab}</h2>
            <p className="muted">This lab is under development. Will be available soon.</p>
            <Link to="/" className="btn btn-outline-light w-25">Back</Link>
        </div>
    );
}