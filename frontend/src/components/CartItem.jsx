import { Link } from 'react-router-dom';
import { Minus, Plus, Trash2 } from 'lucide-react';
import { formatCurrency, FALLBACK_PRODUCT_IMAGE } from '../utils/format';

export default function CartItem({ item, onUpdateQuantity, onRemove, busy }) {
  return (
    <div className="flex flex-col sm:flex-row sm:items-center gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
      <Link to={`/products/${item.productId}`} className="h-24 w-24 rounded-lg bg-slate-100 overflow-hidden shrink-0">
        <img
          src={item.imageUrl || FALLBACK_PRODUCT_IMAGE}
          alt={item.productName}
          onError={(e) => {
            e.currentTarget.src = FALLBACK_PRODUCT_IMAGE;
          }}
          className="h-full w-full object-cover"
        />
      </Link>

      <div className="flex-1 min-w-0">
        <Link to={`/products/${item.productId}`} className="text-base font-semibold text-slate-900 hover:text-blue-600 line-clamp-1">
          {item.productName}
        </Link>
        <p className="text-sm text-slate-600 mt-0.5">
          Unit Price: <span className="font-medium text-slate-900">{formatCurrency(item.unitPrice)}</span>
        </p>
        <p className={`text-xs mt-1 font-medium ${item.available ? 'text-emerald-600' : 'text-red-600'}`}>
          {item.available ? `${item.stockQuantity} in stock` : 'Insufficient stock or unavailable'}
        </p>
      </div>

      <div className="flex items-center justify-between sm:justify-end gap-4">
        <div className="inline-flex items-center rounded-lg border border-slate-300 bg-slate-50">
          <button
            type="button"
            disabled={busy || item.quantity <= 1}
            onClick={() => onUpdateQuantity(item.productId, item.quantity - 1)}
            className="p-2 text-slate-600 hover:text-slate-900 disabled:opacity-40"
            aria-label="Decrease quantity"
          >
            <Minus className="h-4 w-4" />
          </button>
          <span className="px-3 text-sm font-semibold text-slate-900 min-w-[2rem] text-center">
            {item.quantity}
          </span>
          <button
            type="button"
            disabled={busy || item.quantity >= item.stockQuantity}
            onClick={() => onUpdateQuantity(item.productId, item.quantity + 1)}
            className="p-2 text-slate-600 hover:text-slate-900 disabled:opacity-40"
            aria-label="Increase quantity"
          >
            <Plus className="h-4 w-4" />
          </button>
        </div>

        <div className="text-right min-w-[96px]">
          <p className="text-base font-bold text-slate-900">{formatCurrency(item.lineTotal)}</p>
        </div>

        <button
          type="button"
          disabled={busy}
          onClick={() => onRemove(item.productId)}
          className="rounded-lg p-2 text-slate-400 hover:bg-red-50 hover:text-red-600 transition-colors"
          aria-label="Remove item"
        >
          <Trash2 className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
