import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import TopNav from './components/TopNav';
import MainPage from './pages/MainPage';
import Lab1Page from './pages/Lab1Page';
import ComingSoon from './pages/ComingSoon';
import NotFound from './pages/NotFound';
import Lab2Page from "./pages/Lab2Page.jsx";
import Lab3Page from "./pages/Lab3Page.jsx";
import Lab4Page from "./pages/Lab4Page.jsx";
import Lab5Page from "./pages/Lab5Page.jsx";

export default function App() {
    return (
        <Router>
            <div className="app-wrapper min-vh-100 text-light">
                <TopNav />
                <main className="container py-4">
                    <Routes>
                        <Route path="/" element={<MainPage />} />
                        <Route path="/lab1" element={<Lab1Page />} />
                        <Route path="/lab2" element={<Lab2Page />} />
                        <Route path="/lab3" element={<Lab3Page />} />
                        <Route path="/lab4" element={<Lab4Page />} />
                        <Route path="/lab5" element={<Lab5Page />} />
                        <Route path="*" element={<NotFound />} />
                    </Routes>
                </main>
            </div>
        </Router>
    );
}