import { useState, useRef, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Bot, Send, X, MessageSquare, Sparkles } from 'lucide-react';
import { aiService } from '../services/aiService';
import { formatCurrency, getErrorMessage } from '../utils/format';

const QUICK_PROMPTS = [
  'Suggest a laptop bag under 2000 rupees',
  'Show me wireless headphones',
  'Which products are suitable for office use?',
  'What is the return policy?'
];

export default function AIChatWidget({ embedded = false }) {
  const [open, setOpen] = useState(embedded);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [messages, setMessages] = useState([
    {
      id: 'welcome',
      role: 'assistant',
      text: 'Hello! I am SmartCart AI. Ask me to recommend products by budget, compare items, search our catalog in plain English, or explain store policies.',
      products: []
    }
  ]);
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, open]);

  const sendMessage = async (textToSend) => {
    const query = (textToSend ?? input).trim();
    if (!query || loading) return;

    const userMsg = { id: Date.now() + '-u', role: 'user', text: query };
    setMessages((prev) => [...prev, userMsg]);
    if (!textToSend) setInput('');
    setLoading(true);

    try {
      const response = await aiService.askAssistant(query);
      setMessages((prev) => [
        ...prev,
        {
          id: Date.now() + '-a',
          role: 'assistant',
          text: response.answer,
          products: response.products || []
        }
      ]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        {
          id: Date.now() + '-err',
          role: 'assistant',
          text: getErrorMessage(err, 'Unable to reach SmartCart AI right now. Please try again.'),
          products: []
        }
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    sendMessage();
  };

  const chatBody = (
    <div className={`flex flex-col bg-white ${embedded ? 'rounded-2xl border border-slate-200 shadow-sm h-[500px]' : 'rounded-2xl border border-slate-200 shadow-2xl h-[520px] w-[360px] sm:w-[400px]'}`}>
      <div className="flex items-center justify-between px-4 py-3 bg-blue-600 text-white rounded-t-2xl">
        <div className="flex items-center gap-2.5">
          <div className="h-8 w-8 rounded-lg bg-white/15 flex items-center justify-center">
            <Bot className="h-5 w-5" />
          </div>
          <div>
            <h3 className="text-sm font-semibold">SmartCart AI Assistant</h3>
            <p className="text-[11px] text-blue-100">Grounded in live MongoDB catalog</p>
          </div>
        </div>
        {!embedded && (
          <button
            type="button"
            onClick={() => setOpen(false)}
            className="rounded-lg p-1 hover:bg-white/15 transition-colors"
            aria-label="Close AI assistant"
          >
            <X className="h-4 w-4" />
          </button>
        )}
      </div>

      <div className="flex-1 overflow-y-auto p-4 space-y-4 bg-slate-50">
        {messages.map((msg) => (
          <div key={msg.id} className={`flex flex-col ${msg.role === 'user' ? 'items-end' : 'items-start'}`}>
            <div
              className={`max-w-[88%] rounded-xl px-3.5 py-2.5 text-sm whitespace-pre-line leading-relaxed ${
                msg.role === 'user'
                  ? 'bg-blue-600 text-white rounded-br-sm'
                  : 'bg-white text-slate-800 border border-slate-200 shadow-sm rounded-bl-sm'
              }`}
            >
              {msg.text}
            </div>

            {msg.products && msg.products.length > 0 && (
              <div className="mt-2 w-full max-w-[92%] space-y-1.5">
                {msg.products.map((prod) => (
                  <Link
                    key={prod.id}
                    to={`/products/${prod.id}`}
                    className="flex items-center justify-between gap-3 rounded-lg border border-slate-200 bg-white px-3 py-2 hover:border-blue-400 transition-colors"
                  >
                    <div className="min-w-0">
                      <p className="text-xs font-semibold text-slate-900 truncate">{prod.name}</p>
                      <p className="text-[11px] text-slate-500">
                        {prod.categoryName} · {prod.stockQuantity > 0 ? `${prod.stockQuantity} in stock` : 'Out of stock'}
                      </p>
                    </div>
                    <span className="text-xs font-bold text-blue-600 shrink-0">
                      {formatCurrency(prod.price)}
                    </span>
                  </Link>
                ))}
              </div>
            )}
          </div>
        ))}

        {loading && (
          <div className="flex items-center gap-2 text-xs text-slate-500 bg-white border border-slate-200 rounded-xl px-3 py-2 w-fit">
            <Sparkles className="h-3.5 w-3.5 text-blue-600 animate-pulse" />
            Searching SmartCart catalog...
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      <div className="px-3 pt-2 pb-1 bg-white border-t border-slate-100 flex gap-1.5 overflow-x-auto">
        {QUICK_PROMPTS.map((q) => (
          <button
            key={q}
            type="button"
            onClick={() => sendMessage(q)}
            className="shrink-0 rounded-full border border-slate-200 bg-slate-50 px-2.5 py-1 text-[11px] font-medium text-slate-700 hover:border-blue-400 hover:text-blue-600 transition-colors"
          >
            {q}
          </button>
        ))}
      </div>

      <form onSubmit={handleSubmit} className="p-3 bg-white border-t border-slate-200 rounded-b-2xl flex items-center gap-2">
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          maxLength={500}
          placeholder="Ask about products, prices, or policies..."
          className="flex-1 rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none"
        />
        <button
          type="submit"
          disabled={loading || !input.trim()}
          className="rounded-lg bg-blue-600 p-2.5 text-white hover:bg-blue-700 disabled:opacity-40 transition-colors"
          aria-label="Send message"
        >
          <Send className="h-4 w-4" />
        </button>
      </form>
    </div>
  );

  if (embedded) {
    return chatBody;
  }

  return (
    <div className="fixed bottom-5 right-5 z-40">
      {open ? (
        chatBody
      ) : (
        <button
          type="button"
          onClick={() => setOpen(true)}
          className="inline-flex items-center gap-2 rounded-full bg-blue-600 px-4 py-3 text-sm font-semibold text-white shadow-lg hover:bg-blue-700 transition-all"
        >
          <MessageSquare className="h-5 w-5" />
          <span>Ask SmartCart AI</span>
        </button>
      )}
    </div>
  );
}
