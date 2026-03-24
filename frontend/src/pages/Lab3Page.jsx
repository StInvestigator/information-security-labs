import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';

export default function Lab3Page() {
    const navigate = useNavigate();

    const [text, setText] = useState("");
    const [fileToEncode, setFileToEncode] = useState(null);
    const [fileToDecode, setFileToDecode] = useState(null);

    const [error, setError] = useState("");
    const [running, setRunning] = useState(false);
    const [result, setResult] = useState(null);
    const [resultMessage, setResultMessage] = useState("");

    const getFilenameFromDisposition = (disposition, fallback) => {
        if (!disposition) return fallback;
        const match = disposition.match(/filename\*?=(?:UTF-8'')?"?([^"]+)"?/i);
        return match && match[1] ? decodeURIComponent(match[1]) : fallback;
    };

    const downloadBlob = (blob, filename) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        a.remove();
        setTimeout(() => window.URL.revokeObjectURL(url), 30_000);
    };

    const sendFile = async (endpoint, file, password, defaultFilename) => {
        if (!file) return setError("Please select a file");
        if (!password.trim()) return setError("Please enter a password");

        setRunning(true);
        setError("");
        setResult(null);

        try {
            const formData = new FormData();
            formData.append("file", file);
            formData.append("password", password);

            const resp = await fetch(endpoint, { method: "POST", body: formData });

            if (!resp.ok) {
                const errText = await resp.text();
                throw new Error(errText || "Server error");
            }

            const disposition = resp.headers.get("content-disposition");
            const filename = getFilenameFromDisposition(disposition, defaultFilename);

            const blob = await resp.blob();
            downloadBlob(blob, filename);

            setResult({ type: "success", filename });
            setResultMessage(`File processed and downloaded as ${filename}`);
        } catch (err) {
            setError(err.message === "Failed to fetch"
                ? "Error occurred while loading file, try selecting it again"
                : err.message
            );
        } finally {
            setRunning(false);
        }
    };

    const encryptFile = () => {
        sendFile("/api/lab3/encrypt", fileToEncode, text, `${fileToEncode?.name}.rc5`);
    };

    const decryptFile = () => {
        const defaultName = `decrypted-${fileToDecode?.name?.replace(/\.rc5$/i, "")}`;
        sendFile("/api/lab3/decrypt", fileToDecode, text, defaultName);
    };

    return (
        <div className="card card-custom p-4 text-gray">
            <div className="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h2 className="mb-1 text-light">Lab 3 — RC5 cipher algorithm</h2>
                    <div className="muted">Encode or decode with RC5</div>
                </div>
                <button className="btn btn-outline-light" onClick={() => navigate('/')}>
                    Back to Home
                </button>
            </div>

            <div className="row">
                <div className="col-lg-6">
                    <div className="mb-4">
                        <label className="form-label">Enter your password</label>
                        <input
                            type="text"
                            className="form-control"
                            value={text}
                            onChange={e => setText(e.target.value)}
                        />
                    </div>
                    <div className="mb-4">
                        <label className="form-label">Select a file to encode</label>
                        <div className="d-flex gap-2">
                            <input
                                style={{width:"78%"}}
                                type="file"
                                className="form-control"
                                onChange={e => setFileToEncode(e.target.files[0] || null)}
                            />
                            <button
                                className="btn btn-primary"
                                disabled={running}
                                onClick={encryptFile}
                            >
                                {running ? "Processing..." : "Encode file"}
                            </button>
                        </div>
                    </div>

                    <div className="mb-4">
                        <label className="form-label">Select a file to decode</label>
                        <div className="d-flex gap-2">
                            <input
                                style={{width:"78%"}}
                                type="file"
                                className="form-control"
                                onChange={e => setFileToDecode(e.target.files[0] || null)}
                            />
                            <button
                                className="btn btn-success"
                                disabled={running}
                                onClick={decryptFile}
                            >
                                {running ? "Processing..." : "Decode file"}
                            </button>
                        </div>
                    </div>

                </div>

                <div className="col-lg-6">
                    <h5 className="text-light">Results</h5>
                    {error && <div className="alert alert-danger mt-3">{error}</div>}
                    {running && <div className="alert alert-info">Processing...</div>}
                    {!running && !result && !error && <div className="muted">Results will appear here.</div>}
                    {result && !error && <div className="alert alert-success">{resultMessage}</div>}
                </div>
            </div>
        </div>
    );
}