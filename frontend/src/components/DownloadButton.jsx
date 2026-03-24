import React from 'react';

export default function DownloadButton({data, filename, mimeType, buttonText}) {
    const handleDownload = () => {
        const blob = new Blob([data], {type: mimeType});

        const url = window.URL.createObjectURL(blob);

        const link = document.createElement('a');
        link.href = url;
        link.download = filename;

        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);

        window.URL.revokeObjectURL(url);
    };

    return (
        <button onClick={handleDownload} className="btn btn-outline-success">
            {buttonText}
        </button>
    );
};
