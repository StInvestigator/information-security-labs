import React, {useEffect, useState} from 'react';
import {useNavigate} from 'react-router-dom';
import DownloadButton from "../components/DownloadButton.jsx";

export default function Lab1Page() {
    const navigate = useNavigate();

    const [form, setForm] = useState({
        numbersCount: 10, a: 512, c: 144, m: 2097151, x0: 3
    });

    const [errors, setErrors] = useState({});
    const [running, setRunning] = useState(false);
    const [result, setResult] = useState(null);
    const [showAll, setShowAll] = useState(false);
    const [payload, setPayload] = useState({});

    useEffect(() => {
        runLab();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    function validate(values) {
        const e = {};
        if (values.numbersCount > 1_000_000 || values.numbersCount < 1) e.numbersCount = 'n must be an integer between 1 and 1,000,000';
        if (values.m > 2_147_483_647 || values.m < 0) e.m = 'm must be an integer between 0 and 2,147,483,647';
        if (values.a >= values.m || values.a < 0) e.a = 'a must be an integer between 0 and m-1';
        if (values.c >= values.m || values.c < 0) e.c = 'c must be an integer between 0 and m-1';
        if (values.x0 >= values.m || values.x0 < 0) e.x0 = 'x0 must be an integer between 0 and m-1';
        return e;
    }

    function onChange(e) {
        const {name, value} = e.target;
        setForm((s) => ({...s, [name]: value}));
    }

    async function runLab() {
         const loc_payload = {
            numbersCount: parseInt(form.numbersCount, 10),
            a: parseInt(form.a, 10),
            c: parseInt(form.c, 10),
            m: parseInt(form.m, 10),
            x0: parseInt(form.x0, 10)
        };
         setPayload(loc_payload)

        const validation = validate(loc_payload);
        setErrors(validation);
        if (Object.keys(validation).length > 0) {
            return;
        }

        setRunning(true);
        setResult(null);

        try {
            const resp = await fetch('/api/lab1/run', {
                method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(loc_payload)
            });
            if (!resp.ok) {
                const text = await resp.text();
                console.log(text)
            }
            const data = await resp.json();
            setResult({
                sequence: Array.isArray(data.sequence) ? data.sequence : [],
                period: data.period ?? null,
                estimatedPi: data.estimatedPi ?? null
            });
            setShowAll(false);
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
                <h2 className="mb-1 text-light">Lab 1 — Pseudorandom numbers generation</h2>
                <div className="muted">Generator parameters and quick estimate. Sequence is saved on the server.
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
                    runLab();
                }}>
                    <div className="mb-2">
                        <label className="form-label">Number of values (n)</label>
                        <input name="numbersCount" value={form.numbersCount} onChange={onChange} type="number"
                               min={1} max={1000000}
                               className={`form-control ${errors.numbersCount ? 'is-invalid' : ''}`}/>
                        <div className="invalid-feedback">{errors.numbersCount}</div>
                    </div>

                    <div className="mb-2">
                        <label className="form-label">a</label>
                        <input name="a" value={form.a} onChange={onChange} type="number" min={0}
                               className={`form-control ${errors.a ? 'is-invalid' : ''}`}/>
                        <div className="invalid-feedback">{errors.a}</div>
                    </div>

                    <div className="mb-2">
                        <label className="form-label">c</label>
                        <input name="c" value={form.c} onChange={onChange} type="number" min={0}
                               className={`form-control ${errors.c ? 'is-invalid' : ''}`}/>
                        <div className="invalid-feedback">{errors.c}</div>
                    </div>
                    <div className="mb-2">
                        <label className="form-label">m</label>
                        <input name="m" value={form.m} onChange={onChange} type="number" min={0}
                               className={`form-control ${errors.m ? 'is-invalid' : ''}`}/>
                        <div className="invalid-feedback">{errors.m}</div>
                    </div>

                    <div className="mb-3">
                        <label className="form-label">x0 (seed)</label>
                        <input name="x0" value={form.x0} onChange={onChange} type="number" min={0}
                               className={`form-control ${errors.x0 ? 'is-invalid' : ''}`}/>
                        <div className="invalid-feedback">{errors.x0}</div>
                    </div>

                    <div className="d-flex gap-2">
                        <button type="submit" className="btn btn-primary"
                                disabled={running}>{running ? 'Running...' : 'Run'}</button>
                        <button type="button" className="btn btn-outline-light" onClick={() => {
                            setForm({numbersCount: 10, a: 512, c: 144, m: 2097151, x0: 3});
                            setErrors({});
                        }}>Reset
                        </button>
                    </div>
                </form>

                <div className="mt-3 muted small">Hint: increasing n will increase processing time.
                </div>
            </div>

            <div className="col-lg-7">
                <div className="mb-3">
                    <h5 className="text-light">Results</h5>
                    {running && <div className="alert alert-info">Processing...</div>}
                    {!running && result && result.error && <div className="alert alert-danger">{result.error}</div>}

                    {!result && !running && <div className="muted">Results will appear here after execution.</div>}

                    {result && !result.error && (<div>
                        <div className="mb-2">
                            <strong>Period:</strong> {result.period ?? '—'}
                        </div>
                        <div className="mb-2">
                            <strong>Estimated π
                                (Cesàro):</strong> {result.estimatedPi ? Number(result.estimatedPi).toFixed(6) : '—'}
                        </div>

                        <div className="mb-2">
                            <div className="d-flex justify-content-between align-items-center mb-2">
                                <div><strong>Sequence
                                    (showing {showAll ? result.sequence.length : Math.min(50, result.sequence.length)}):</strong>
                                </div>
                                <button className="btn btn-sm btn-outline-light me-2"
                                        onClick={() => setShowAll(!showAll)}>{showAll ? 'Show 50' : 'Show all'}</button>
                            </div>

                            <pre className="sequence text-white small">
                                {result.sequence && result.sequence.length > 0 ? (showAll ? result.sequence.join('\n') : result.sequence.slice(0, 50).join('\n')) : 'Empty'}
                            </pre>
                        </div>
                        <div className="mb-2">
                            <DownloadButton
                                data={"Generator parameters:\n" +
                                    "n = " + payload.numbersCount + "\n" +
                                    "a = " + payload.a + "\n" +
                                    "c = " + payload.c + "\n" +
                                    "m = " + payload.m + "\n" +
                                    "x0 = " + payload.x0 + "\n" +
                                    "\nGenerated sequence:\n" + result.sequence.join('\n')
                                }
                                filename={"pseudorand_" + payload.numbersCount + "_" + payload.a + "_" + payload.c + "_" + payload.m + "_" + payload.x0 + ".txt"}
                                mimeType={"text/plain"}
                                buttonText={"Save results to file"}
                            />
                        </div>
                    </div>)}
                </div>
            </div>
        </div>
    </div>);
}