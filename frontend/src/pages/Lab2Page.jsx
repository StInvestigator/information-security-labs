import React, {useState} from 'react';
import {useNavigate} from 'react-router-dom';
import DownloadButton from "../components/DownloadButton.jsx";

export default function Lab2Page() {
    const navigate = useNavigate();

    const [text, setText] = useState("");
    const [fileToHash, setFileToHash] = useState(null);
    const [verifyHashFile, setVerifyHashFile] = useState(null);

    const [error, setError] = useState("");
    const [running, setRunning] = useState(false);
    const [result, setResult] = useState(null);
    const [filenameToSave, setFilenameToSave] = useState("message");

    async function hashString() {
        setRunning(true);
        setError("");
        setResult(null);

        try {
            const resp = await fetch('/api/lab2/hash-string', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: text + " "
            });

            const data = await resp.json();
            if (!resp.ok) throw new Error(data.message || "Server error");
            setFilenameToSave("message")
            setResult(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setRunning(false);
        }
    }

    async function hashFile() {
        if (!fileToHash) {
            setError("Please select a file");
            return;
        }

        const formData = new FormData();
        formData.append("file", fileToHash);

        setRunning(true);
        setError("");
        setResult(null);

        try {
            const resp = await fetch('/api/lab2/hash-file', {
                method: 'POST',
                body: formData
            });

            const data = await resp.json();
            if (!resp.ok) throw new Error(data.message || "Server error");

            setFilenameToSave(fileToHash.name)
            setResult(data);
        } catch (err) {
            if(err.message === "Failed to fetch"){
                setError("Error occurred while loading file, try selecting it again");
            }
            else setError(err.message);
        } finally {
            setRunning(false);
        }
    }

    async function verifyFiles() {
        if (!fileToHash || !verifyHashFile) {
            setError("Please select both files");
            return;
        }

        const formData = new FormData();
        formData.append("file", fileToHash);
        formData.append("hashFile", verifyHashFile);

        setRunning(true);
        setError("");
        setResult(null);

        try {
            const resp = await fetch('/api/lab2/verify-file', {
                method: 'POST',
                body: formData
            });

            const data = await resp.json();
            if (!resp.ok) throw new Error(data.message || "Verification failed");

            setFilenameToSave(fileToHash.name)
            setResult(data);
        } catch (err) {
            if(err.message === "Failed to fetch"){
                setError("Error occurred while loading files, try selecting them again");
            }
            else setError(err.message);
        } finally {
            setRunning(false);
        }
    }

    return (
        <div className="card card-custom p-4 text-gray">
            <div className="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h2 className="mb-1 text-light">Lab 2 — MD5 hashing algorithm</h2>
                    <div className="muted">Generate and verify MD5 hashes</div>
                </div>
                <button className="btn btn-outline-light" onClick={() => navigate('/')}>
                    Back to Home
                </button>
            </div>

            <div className="row">
                <div className="col-lg-6">

                    {/* HASH STRING */}
                    <div className="mb-4">
                        <label className="form-label">Enter your message</label>
                        <div className="d-flex gap-2 justify-content-between">
                            <input
                                style={{width: "77%"}}
                                type="text"
                                className="form-control"
                                value={text}
                                onChange={(e) => setText(e.target.value)}
                            />
                            <button
                                className="btn btn-primary"
                                disabled={running}
                                onClick={hashString}
                            >
                                {running ? "Processing..." : "Hash string"}
                            </button>
                        </div>
                    </div>

                    {/* HASH FILE */}
                    <div className="mb-4">
                        <label className="form-label">Select a file</label>
                        <div className="d-flex gap-2 justify-content-between">
                            <input
                                style={{width: "77%"}}
                                type="file"
                                className="form-control"
                                onChange={(e) => setFileToHash(e.target.files[0])}
                            />
                            <button
                                className="btn btn-light"
                                disabled={running}
                                onClick={hashFile}
                            >
                                {running ? "Processing..." : "Hash file"}
                            </button>
                        </div>
                    </div>

                    {/* VERIFY FILE */}
                    <div className="mb-4">
                        <label className="form-label">Select the hash file</label>
                        <div className="d-flex gap-2 justify-content-between">
                            <input
                                style={{width: "77%"}}
                                type="file"
                                className="form-control"
                                onChange={(e) => setVerifyHashFile(e.target.files[0])}
                            />
                            <button
                                className="btn btn-success"
                                disabled={running}
                                onClick={verifyFiles}
                            >
                                {running ? "Processing..." : "Verify file"}
                            </button>
                        </div>
                    </div>

                    {error && <div className="alert alert-danger mt-3">{error}</div>}
                </div>

                {/* RESULTS */}
                <div className="col-lg-6">
                    <h5 className="text-light">Results</h5>

                    {running && <div className="alert alert-info">Processing...</div>}

                    {(error || (!running && !result)) && (
                        <div className="muted">Results will appear here.</div>
                    )}

                    {result && !error && (
                        <div>
                            {result.text && (
                                <div className="mb-2">
                                    <strong>Message:</strong> {result.text}
                                </div>
                            )}
                            {result.hash && (<div>
                                    <div className="mb-2">
                                        <strong>Hash:</strong> {result.hash}
                                    </div>
                                    <div className="mb-2 pt-2">
                                        <DownloadButton
                                            data={result.hash}
                                            filename={filenameToSave + ".md5"}
                                            mimeType={"text/plain"}
                                            buttonText={"Save the hash file"}
                                        />
                                    </div>
                                </div>
                            )}
                        </div>
                    )}
                </div>
            </div>
        </div>
    )
        ;
}