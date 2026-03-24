import React from 'react';
import LabCard from '../components/LabCard';

export default function MainPage() {
    return (
        <div>
            <header className="mb-4">
                <h1 className="h3">Information Security Labs</h1>
                <p className="muted">Select a lab from the list below to view or run.</p>
            </header>

            <div className="row card-deck gy-4 gx-4">
                <div className="col-sm-3 col-md-4 col-lg-3">
                    <LabCard lab={1} enabled={true} description={"Pseudorandom number generator"} />
                </div>
                <div className="col-sm-6 col-md-4 col-lg-3">
                    <LabCard lab={2} enabled={true} description={"MD5 hashing algorithm"} />
                </div>
                <div className="col-sm-6 col-md-4 col-lg-3">
                    <LabCard lab={3} enabled={true} description={"RC5 cipher algorithm"} />
                </div>
                <div className="col-sm-6 col-md-4 col-lg-3">
                    <LabCard lab={4} enabled={true} description={"RSA cipher algorithm"} />
                </div>
                <div className="col-sm-6 col-md-4 col-lg-3">
                    <LabCard lab={5} enabled={true} description={"DSS Digital Signature"} />
                </div>
            </div>
        </div>
    );
}
