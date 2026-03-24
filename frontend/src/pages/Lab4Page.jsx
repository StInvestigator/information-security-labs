import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import DownloadButton from '../components/DownloadButton';

export default function Lab4Page() {
    const navigate = useNavigate();

    const [publicKeyFile, setPublicKeyFile] = useState(null);
    const [privateKeyFile, setPrivateKeyFile] = useState(null);
    const [fileToEncode, setFileToEncode] = useState(null);
    const [fileToDecode, setFileToDecode] = useState(null);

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
            const resp = await fetch("/api/lab4/generate-keys");
            if (!resp.ok) {
                throw new Error("Server error generating keys");
            }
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

    const processFile = async (endpoint, file, keyFile, keyParamName, defaultFilename) => {
        setRunning(true);
        setError("");
        setResult(null);

        try {
            const formData = new FormData();
            formData.append("file", file);
            formData.append(keyParamName, keyFile);

            const resp = await fetch(endpoint, { method: "POST", body: formData });

            if (!resp.ok) {
                const errText = await resp.text();
                throw new Error(errText || "Server error");
            }

            const disposition = resp.headers.get("content-disposition");
            const filename = getFilenameFromDisposition(disposition, defaultFilename);

            const blob = await resp.blob();
            downloadBlob(blob, filename);

            setResult(true);
            setResultMessage(`File processed and downloaded as ${filename}`);
        } catch (err) {
            setError(err.message === "Failed to fetch"
                ? "Error occurred while communicating with the server. Is it running?"
                : err.message
            );
        } finally {
            setRunning(false);
        }
    };

    const encryptFile = () => {
        if (!fileToEncode) return setError("Please select a file to encode");
        if (!publicKeyFile) return setError("Please upload a Public Key first");

        processFile("/api/lab4/encrypt", fileToEncode, publicKeyFile, "publicKey", `encrypted_${fileToEncode?.name}`);
    };

    const decryptFile = () => {
        if (!fileToDecode) return setError("Please select a file to decode");
        if (!privateKeyFile) return setError("Please upload a Private Key first");

        if (!fileToDecode.name.endsWith('.rsa')) {
            // Just a warning, doesn't stop execution but helps the user
            console.warn("The file doesn't have an .rsa extension. Trying to decrypt anyway.");
        }

        const defaultName = fileToDecode?.name?.replace(".rsa", "") || "decrypted_file";
        processFile("/api/lab4/decrypt", fileToDecode, privateKeyFile, "privateKey", defaultName);
    };

    return (
        <div className="card card-custom p-4 text-gray">
            <div className="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h2 className="mb-1 text-light">Lab 4 — RSA cipher algorithm</h2>
                    <div className="muted">Encode or decode files with RSA</div>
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
                                {running && !fileToEncode && !fileToDecode ? "Generating..." : "Generate New Key Pair"}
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
                        <label className="form-label">Select a file to encode</label>
                        <div className="d-flex gap-2">
                            <input
                                style={{ width: "78%" }}
                                type="file"
                                className="form-control"
                                onChange={e => setFileToEncode(e.target.files[0] || null)}
                            />
                            <button
                                className="btn btn-primary"
                                disabled={running}
                                onClick={encryptFile}
                            >
                                Encode file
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
                        <label className="form-label">Select a file to decode</label>
                        <div className="d-flex gap-2">
                            <input
                                style={{ width: "78%" }}
                                type="file"
                                className="form-control"
                                onChange={e => setFileToDecode(e.target.files[0] || null)}
                            />
                            <button
                                className="btn btn-success"
                                disabled={running}
                                onClick={decryptFile}
                            >
                                Decode file
                            </button>
                        </div>
                    </div>

                </div>

                <div className="col-lg-6">
                    <h5 className="text-light">Results & Keys</h5>
                    {error && <div className="alert alert-danger mt-3"><b>Error:</b> {error}</div>}
                    {running && <div className="alert alert-info">Processing...</div>}
                    {!running && !result && !error && !generatedKeys && <div className="muted">Results will appear here.</div>}
                    {!running && result && !error && <div className="alert alert-success">{resultMessage}</div>}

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
                                    filename="public_key.rsak"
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
                                    filename="private_key.rsak"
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