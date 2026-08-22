import { useState, type ReactElement } from "react";
import { useQuery } from "@tanstack/react-query";

interface AuditLogEntry {
    id: number;
    eventType: string;
    severity: "INFO" | "WARNING" | "ERROR";
    orderId: number | null;
    stripeEventId: string | null;
    message: string;
    detail: string | null;
    createdAt: string;
}

interface AuditLogProps {
    token: string;
}

export default function AuditLog({ token }: AuditLogProps): ReactElement {
    const [open, setOpen] = useState(false);

    const { data: entries = [], isLoading, error } = useQuery<AuditLogEntry[]>({
        queryKey: ["auditLog"],
        queryFn: async () => {
            const res = await fetch("/api/admin/audit-log?limit=100", {
                headers: { Authorization: `Bearer ${token}` },
            });
            if (!res.ok) throw new Error("Failed to load audit log");
            return res.json();
        },
        enabled: open && !!token,
    });

    return (
        <div className="options-manager">
            <button className={`options-manager-toggle${open ? " is-open" : ""}`} onClick={() => setOpen(o => !o)}>
                <span className="options-manager-icon">⚠</span>
                Audit Log
                <span className="options-manager-chevron">▾</span>
            </button>
            {open && (
                <div className="audit-log-body">
                    <div className="options-panel">
                        <h3 className="options-panel-title">Recent Payment &amp; Order Errors</h3>
                        {isLoading && <p className="admin-status-msg">Loading...</p>}
                        {error && <p className="admin-error">{(error as Error).message}</p>}
                        {!isLoading && !error && entries.length === 0 && (
                            <p className="admin-status-msg">No errors recorded.</p>
                        )}
                        <ul className="options-list audit-log-list">
                            {entries.map((entry) => (
                                <li key={entry.id} className="options-list-item audit-log-item">
                                    <span className={`audit-severity-badge audit-severity-${entry.severity.toLowerCase()}`}>
                                        {entry.severity}
                                    </span>
                                    <span className="audit-log-message">
                                        {entry.message}
                                        {entry.orderId != null ? ` (Order #${entry.orderId})` : ""}
                                    </span>
                                    <span className="audit-log-timestamp">
                                        {new Date(entry.createdAt).toLocaleString()}
                                    </span>
                                </li>
                            ))}
                        </ul>
                    </div>
                </div>
            )}
        </div>
    );
}
