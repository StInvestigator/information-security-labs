import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import DownloadButton from '../components/DownloadButton';

export default function Lab5Page() {
    const navigate = useNavigate();

    const [publicKeyFile, setPublicKeyFile] = useState(null);
    const [privateKeyFile, setPrivateKeyFile] = useState(null);
    const [fileToSign, setFileToSign] = useState(null);
    const [fileToVerify, setFileToVerify] = useState(null);
    const [signatureFile, setSignatureFile] = useState(null);

    const [generatedKeys, setGeneratedKeys] = useState(null);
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

    const handleGenerateKeys = async () => {
        setRunning(true);
        setError("");
        setResult(null);
        setGeneratedKeys(null);

        try {
            const resp = await fetch("/api/lab5/generate-keys");
            if (!resp.ok) throw new Error("Server error generating keys");

            const data = await resp.json();
            setGeneratedKeys(data);
            setResult(true);
            setResultMessage("Keys generated successfully!");
        } catch (err) {
            setError(err.message);
        } finally {
            setRunning(false);
        }
    };

    const signFile = async () => {
        if (!fileToSign) return setError("Please select a file to sign");
        if (!privateKeyFile) return setError("Please select a private key file");

        setRunning(true);
        setError("");
        setResult(null);

        try {
            const formData = new FormData();
            formData.append("file", fileToSign);
            formData.append("privateKey", privateKeyFile);

            const resp = await fetch("/api/lab5/sign", { method: "POST", body: formData });

            if (!resp.ok) {
                const errText = await resp.text();
                throw new Error(errText || "Server error");
            }

            const disposition = resp.headers.get("content-disposition");
            const filename = getFilenameFromDisposition(disposition, `${fileToSign.name}.sig`);

            const blob = await resp.blob();
            downloadBlob(blob, filename);

            setResult(true);
            setResultMessage(`File signed! Signature downloaded as ${filename}`);
        } catch (err) {
            setError(err.message);
        } finally {
            setRunning(false);
        }
    };

    const verifySignature = async () => {
        if (!fileToVerify) return setError("Please select the original file to verify");
        if (!signatureFile) return setError("Please select a signature file (.sig)");
        if (!publicKeyFile) return setError("Please select a public key file");

        if (!signatureFile.name.endsWith('.sig')) {
            return setError("A signature file usually has a .sig extension. Please make sure you selected the correct file.");
        }

        setRunning(true);
        setError("");
        setResult(null);

        try {
            const formData = new FormData();
            formData.append("file", fileToVerify);
            formData.append("signature", signatureFile);
            formData.append("publicKey", publicKeyFile);

            const resp = await fetch("/api/lab5/verify", { method: "POST", body: formData });

            if (!resp.ok) {
                const errText = await resp.text();
                throw new Error(errText || "Server error");
            }

            const data = await resp.json();
            setResult(true);
            setResultMessage(data.valid
                ? "Signature is Valid (File is unchanged, author is verified)"
                : "Signature is Invalid (File or key mismatch)");
        } catch (err) {
            setError(err.message);
        } finally {
            setRunning(false);
        }
    };

    return (
        <div className="card card-custom p-4 text-gray">
            <div className="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h2 className="mb-1 text-light">Lab 5 — DSS Digital Signature</h2>
                    <div className="muted">Sign files and verify signatures using DSA</div>
                </div>
                <button className="btn btn-outline-light" onClick={() => navigate('/')}>
                    Back to Home
                </button>
            </div>

            <div className="row">
                <div className="col-lg-6">
                    <div className="mb-4">
                        <label className="form-label">Key Management</label>
                        <div>
                            <button
                                className="btn btn-warning w-100"
                                disabled={running}
                                onClick={handleGenerateKeys}
                            >
                                {running && !fileToSign && !fileToVerify ? "Generating..." : "Generate New Key Pair"}
                            </button>
                        </div>
                    </div>

                    <div className="mb-4 border-top pt-3">
                        <div className="mb-4">
                            <label className="form-label">Upload Private Key</label>
                            <input
                                type="file"
                                className="form-control"
                                onChange={e => setPrivateKeyFile(e.target.files[0] || null)}
                            />
                        </div>
                        <label className="form-label">Select a file to sign</label>
                        <div className="d-flex gap-2">
                            <input
                                style={{ width: "78%" }}
                                type="file"
                                className="form-control"
                                onChange={e => setFileToSign(e.target.files[0] || null)}
                            />
                            <button
                                className="btn btn-primary"
                                disabled={running}
                                onClick={signFile}
                            >
                                Sign file
                            </button>
                        </div>
                    </div>

                    <div className="mb-4 border-top pt-3">
                        <div className="mb-3">
                            <label className="form-label">Upload Public Key</label>
                            <input
                                type="file"
                                className="form-control"
                                onChange={e => setPublicKeyFile(e.target.files[0] || null)}
                            />
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Upload Signature File (.sig)</label>
                            <input
                                type="file"
                                className="form-control"
                                onChange={e => setSignatureFile(e.target.files[0] || null)}
                            />
                        </div>
                        <label className="form-label">Select original file to verify</label>
                        <div className="d-flex gap-2">
                            <input
                                style={{ width: "78%" }}
                                type="file"
                                className="form-control"
                                onChange={e => setFileToVerify(e.target.files[0] || null)}
                            />
                            <button
                                className="btn btn-success"
                                disabled={running}
                                onClick={verifySignature}
                            >
                                Verify
                            </button>
                        </div>
                    </div>

                </div>

                <div className="col-lg-6">
                    <h5 className="text-light">Results & Keys</h5>
                    {error && <div className="alert alert-danger mt-3"><b>Error:</b> {error}</div>}
                    {running && <div className="alert alert-info">Processing...</div>}
                    {!running && !result && !error && !generatedKeys && <div className="muted">Results will appear here.</div>}
                    {!running && result && !error && <div className={resultMessage === "Signature is Invalid (File or key mismatch)" ? "alert alert-danger" : "alert alert-success"}>{resultMessage}</div>}

                    {generatedKeys && (
                        <div className="mt-3">
                            <div className="mb-3">
                                <label className="form-label text-light">Public Key (Base64)</label>
                                <textarea
                                    className="form-control mb-2"
                                    rows="3"
                                    readOnly
                                    value={generatedKeys.publicKey}
                                />
                                <DownloadButton
                                    data={generatedKeys.publicKey}
                                    filename="public_key.dsak"
                                    mimeType="text/plain"
                                    buttonText="Download Public Key"
                                />
                            </div>

                            <div>
                                <label className="form-label text-light">Private Key (Base64)</label>
                                <textarea
                                    className="form-control mb-2"
                                    rows="3"
                                    readOnly
                                    value={generatedKeys.privateKey}
                                />
                                <DownloadButton
                                    data={generatedKeys.privateKey}
                                    filename="private_key.dsak"
                                    mimeType="text/plain"
                                    buttonText="Download Private Key"
                                />
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}