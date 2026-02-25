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
                    <LabCard lab={3} enabled={false} description={"There will be a description later"} />
                </div>
                <div className="col-sm-6 col-md-4 col-lg-3">
                    <LabCard lab={4} enabled={false} description={"There will be a description later"} />
                </div>
                <div className="col-sm-6 col-md-4 col-lg-3">
                    <LabCard lab={5} enabled={false} description={"There will be a description later"} />
                </div>
            </div>
        </div>
    );
}
