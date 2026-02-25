import React, {useState} from 'react';
import {useNavigate} from 'react-router-dom';

export default function Lab2Page() {
    const navigate = useNavigate();

    // defaults as requested
    const [form, setForm] = useState({
        text: ""
    });

    const [error, setError] = useState("");
    const [running, setRunning] = useState(false);
    const [result, setResult] = useState(null);

    function onChange(e) {
        const {name, value} = e.target;
        setForm((s) => ({...s, [name]: value}));
    }

    async function runLab2(mode) {
        const payload = form.text + " "

        setRunning(true);
        setResult(null);

        try {
            const resp = await fetch(
                mode === "message" ? '/api/lab2/hash-string' :
                    mode === "file" ? '/api/lab2/hash-file' :
                        '/api/lab2/verify-file', {
                    method: 'POST', headers: {'Content-Type': 'application/json'}, body: payload
                });
            if (!resp.ok) {
                if (resp.status === 404) {
                    setError("File cant be found or opened, try changing the path");
                }
                else{
                    setError("Error occurred, try changing your input");
                }
                console.log(resp)
            }
            const data = await resp.json();
            setResult({
                hash: data.hash,
                text: data.text
            });
        } catch (err) {
            console.error(err);
            setResult({error: err.message || 'Server error'});
        } finally {
            setRunning(false);
        }
    }

    return (<div className="card card-custom p-4 text-gray">
        <div className="d-flex justify-content-between align-items-start mb-3">
            <div>
                <h2 className="mb-1 text-light">Lab 2 — MD5 hashing algorithm</h2>
                <div className="muted">Generates hash that will be saved on the server.
                </div>
            </div>
            <div>
                <button className="btn btn-outline-light me-2" onClick={() => navigate('/')}>Back to Home</button>
            </div>
        </div>

        <div className="row">
            <div className="col-lg-5 mb-3 text-gray">
                <form onSubmit={(e) => {
                    e.preventDefault();
                }}>
                    <div className="mb-2">
                        <label className="form-label">Message or path to file</label>
                        <input name="text" value={form.text} onChange={onChange} type="text"
                               className={`form-control ${error ? 'is-invalid' : ''}`}/>
                        {/*<div className="invalid-feedback">{error}</div>*/}
                    </div>

                    <div className="d-flex gap-2">
                        <button type="button" className="btn btn-primary"
                                disabled={running} onClick={() => {
                            setError("");
                            runLab2("message")
                        }}>{running ? 'Running...' : 'Hash string'}</button>
                        <button type="button" className="btn btn-light"
                                disabled={running} onClick={() => {
                            setError("");
                            runLab2("file")
                        }}>{running ? 'Running...' : 'Hash file'}</button>
                        <button type="button" className="btn btn-success"
                                disabled={running} onClick={() => {
                            setError("");
                            runLab2("verify")
                        }}>{running ? 'Running...' : 'Verify file'}</button>
                    </div>
                </form>

                <div className="mt-3 muted small">Hint: Before clicking "Hash file" or "Verify file" make sure that
                    you entered a correct path to the file in text input field. <div>Example: "lab2/helloworld.txt"</div>
                </div>
            </div>

            <div className="col-lg-7">
                <div className="mb-3">
                    <h5 className="text-light">Results</h5>
                    {running && <div className="alert alert-info">Processing...</div>}
                    {!running && result && error && <div className="alert alert-danger">{error}</div>}
                    {!running && result && result.error && !error && <div className="alert alert-danger">{result.error}</div>}

                    {!result && !running &&
                        <div className="muted">Results will appear here after execution.</div>}

                    {result && !error && !result.error && (<div>
                        <div className="mb-2">
                            <strong>Message: </strong> {result.text ?? '—'}
                        </div>
                        <div className="mb-2">
                            <strong>Hash:</strong> {result.hash ?? '—'}
                        </div>
                    </div>)}
                </div>
            </div>
        </div>
    </div>);
}