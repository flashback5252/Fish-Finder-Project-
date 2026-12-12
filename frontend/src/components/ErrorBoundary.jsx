import { Component } from 'react';

/**
 * Catches rendering errors anywhere below it so the app shows a message instead of a blank page.
 */
export default class ErrorBoundary extends Component {
    constructor(props) {
        super(props);
        this.state = { error: null };
    }

    static getDerivedStateFromError(error) {
        return { error };
    }

    componentDidCatch(error, info) {
        console.error('Fish Finder crashed:', error, info.componentStack);
    }

    render() {
        if (!this.state.error) return this.props.children;
        return (
            <div style={{ padding: 32, fontFamily: 'system-ui, sans-serif', color: '#0f172a' }}>
                <h1 style={{ fontSize: '1.3rem', marginTop: 0 }}>Something went wrong.</h1>
                <p style={{ color: '#475569' }}>{String(this.state.error?.message || this.state.error)}</p>
                <button
                    onClick={() => window.location.reload()}
                    style={{ background: '#0284c7', color: 'white', border: 'none', borderRadius: 6, padding: '8px 14px', cursor: 'pointer', fontWeight: 600 }}
                >
                    Reload
                </button>
            </div>
        );
    }
}
