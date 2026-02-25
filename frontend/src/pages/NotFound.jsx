import React from 'react';
import { Link } from 'react-router-dom';

export default function NotFound() {
    return (
        <div className="text-center py-5">
            <h3>Page not found</h3>
            <p className="muted">Try returning to the homepage.</p>
            <Link to="/" className="btn btn-primary">Home</Link>
        </div>
    );
}
