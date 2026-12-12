import { useState } from 'react';
import { fetchJson } from '../lib/api';

/**
 * AI-powered fishing assistant chat component.
 * Provides an interactive chat interface to ask questions about fishing conditions,
 * lures, parking spots, and stream conditions for the selected water body.
 *
 * @param {Object} props - Component props
 * @param {Object|null} props.selectedWater - Currently selected water body with creek information
 * @param {Object|null} props.liveData - Live data for the selected creek (water level, temp, weather)
 * @returns {JSX.Element} The rendered chat assistant component
 */
export default function FishingAssistant({ selectedWater, liveData }) {
    /** @type {[boolean, Function]} Whether the chat panel is open */
    const [open, setOpen] = useState(false);

    /** @type {[string, Function]} Current user input in the chat */
    const [input, setInput] = useState('');

    /** @type {[boolean, Function]} Loading state for AI response */
    const [loading, setLoading] = useState(false);

    /** @type {[Array<{role: 'user'|'bot', text: string}>, Function]} Chat message history */
    const [messages, setMessages] = useState([
        { role: 'bot', text: 'Hi! Ask me about trout lures, parking spots, or today’s stream conditions.' }
    ]);

    /**
     * Sends a user question to the AI backend and displays the response.
     * Includes context about the selected water body and live conditions.
     *
     * @param {Event} e - Form submit event
     * @returns {Promise<void>}
     */
    async function sendQuestion(e) {
        e.preventDefault();
        if (!input.trim() || loading) return;

        const userText = input.trim();
        setMessages((prev) => [...prev, { role: 'user', text: userText }]);
        setInput('');
        setLoading(true);

        const context = selectedWater
            ? `${selectedWater.name} (${selectedWater.parkingAccess}), Water Level: ${liveData?.waterLevel ?? 'N/A'} ft, Water Temp: ${liveData?.waterTemp ?? 'N/A'}°F, Weather: ${liveData?.airTemp ?? 'N/A'}°F ${liveData?.condition ?? ''}`
            : 'No creek currently selected.';

        try {
            const data = await fetchJson('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ question: userText, creekContext: context }),
                timeoutMs: 30000
            });
            setMessages((prev) => [...prev, { role: 'bot', text: data.reply || 'No response.' }]);
        } catch (err) {
            const text = err.offline
                ? 'Unable to reach the Fish Finder AI backend. Is the server running?'
                : `Sorry, something went wrong: ${err.message}`;
            setMessages((prev) => [...prev, { role: 'bot', text, error: true }]);
        } finally {
            setLoading(false);
        }
    }

    return (
        <div style={{ position: 'fixed', bottom: 20, right: 20, zIndex: 50, fontFamily: 'system-ui, sans-serif' }}>
            {!open ? (
                <button
                    onClick={() => setOpen(true)}
                    style={{
                        background: '#0f766e', color: 'white', border: 'none', borderRadius: 999,
                        padding: '12px 18px', fontWeight: 600, cursor: 'pointer', boxShadow: '0 4px 12px rgba(0,0,0,0.25)'
                    }}
                >
                    Ask Fish Finder AI
                </button>
            ) : (
                <div style={{
                    width: 320, background: 'white', borderRadius: 12, boxShadow: '0 8px 24px rgba(0,0,0,0.25)',
                    display: 'flex', flexDirection: 'column', overflow: 'hidden', border: '1px solid #e2e8f0'
                }}>
                    <div style={{ background: '#0f172a', color: 'white', padding: '10px 14px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <strong>Fish Finder AI</strong>
                        <button onClick={() => setOpen(false)} style={{ background: 'none', border: 'none', color: 'white', cursor: 'pointer', fontSize: 16 }}>✕</button>
                    </div>
                    <div style={{ height: 220, overflowY: 'auto', padding: 12, display: 'flex', flexDirection: 'column', gap: 8, fontSize: 13 }}>
                        {messages.map((m, i) => (
                            <div key={i} style={{
                                alignSelf: m.role === 'user' ? 'flex-end' : 'flex-start',
                                background: m.role === 'user' ? '#0284c7' : m.error ? '#fef2f2' : '#f1f5f9',
                                color: m.role === 'user' ? 'white' : m.error ? '#991b1b' : '#0f172a',
                                padding: '8px 10px', borderRadius: 8, maxWidth: '85%'
                            }}>
                                {m.text}
                            </div>
                        ))}
                        {loading && <div style={{ fontSize: 12, color: '#64748b' }}>Thinking...</div>}
                    </div>
                    <form onSubmit={sendQuestion} style={{ display: 'flex', borderTop: '1px solid #e2e8f0' }}>
                        <input
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                            placeholder="Best lure for today's water?"
                            maxLength={1000}
                            style={{ flex: 1, border: 'none', padding: '10px 12px', fontSize: 13, outline: 'none' }}
                        />
                        <button type="submit" style={{ background: '#0f766e', color: 'white', border: 'none', padding: '0 14px', cursor: 'pointer', fontWeight: 600 }}>
                            Send
                        </button>
                    </form>
                </div>
            )}
        </div>
    );
}