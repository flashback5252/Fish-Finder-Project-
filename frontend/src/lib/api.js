export const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

/**
 * Error thrown by {@link fetchJson}. `offline` is true when the backend could not be reached at all.
 */
export class ApiError extends Error {
    constructor(message, { status = null, offline = false } = {}) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.offline = offline;
    }
}

/**
 * Fetches JSON from the Fish Finder backend with a timeout and consistent error handling.
 * Throws an {@link ApiError} on network failure, timeout, non-2xx status or invalid JSON.
 *
 * @param {string} path - API path, e.g. "/api/waters"
 * @param {RequestInit & {timeoutMs?: number}} [options]
 * @returns {Promise<any>} Parsed JSON body
 */
export async function fetchJson(path, { timeoutMs = 15000, ...options } = {}) {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), timeoutMs);

    let res;
    try {
        res = await fetch(`${API_BASE}${path}`, { ...options, signal: controller.signal });
    } catch (err) {
        if (err.name === 'AbortError') {
            throw new ApiError('The request timed out. Please try again.', { offline: false });
        }
        throw new ApiError(`Backend offline — check that the server is running at ${API_BASE}.`, { offline: true });
    } finally {
        clearTimeout(timer);
    }

    let data = null;
    try {
        data = await res.json();
    } catch {
        // Non-JSON body; handled below.
    }

    if (!res.ok) {
        const message = data?.message || data?.error || `Request failed (HTTP ${res.status}).`;
        throw new ApiError(message, { status: res.status });
    }
    if (data === null) {
        throw new ApiError('The server returned an invalid response.', { status: res.status });
    }
    return data;
}
