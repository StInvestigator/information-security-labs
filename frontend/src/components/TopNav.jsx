import React from 'react';
import { Link } from 'react-router-dom';

export default function TopNav() {
    return (
        <nav className="topbar navbar navbar-expand-lg navbar-dark mb-4">
            <div className="container">
                <Link to="/" className="navbar-brand d-flex align-items-center">
                    <div className="me-2 lab-badge px-2 py-1 rounded">LABS</div>
                    <div>
                        <div style={{ fontSize: 18, fontWeight: 700 }}>Information Security</div>
                        <div className="muted" style={{ fontSize: 12 }}>Murashko Vladyslav</div>
                    </div>
                </Link>

                <div className="collapse navbar-collapse" id="nav">
                    <ul className="navbar-nav ms-auto">
                        <li className="nav-item">
                            <Link to="/" className="nav-link">Home</Link>
                        </li>
                        <li className="nav-item">
                            <Link to="/lab1" className="nav-link">Lab 1</Link>
                        </li>
                        <li className="nav-item">
                            <Link to="/lab2" className="nav-link">Lab 2</Link>
                        </li>
                        <li className="nav-item">
                            <Link to="/lab3" className="nav-link">Lab 3</Link>
                        </li>
                        <li className="nav-item">
                            <Link to="/lab4" className="nav-link">Lab 4</Link>
                        </li>
                        <li className="nav-item">
                            <Link to="/lab5" className="nav-link">Lab 5</Link>
                        </li>
                    </ul>
                </div>
            </div>
        </nav>
    );
}