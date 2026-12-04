import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingCart, Check } from 'lucide-react';
import { formatCurrency, FALLBACK_PRODUCT_IMAGE, getErrorMessage } from '../utils/format';
import { useAuth } from '../hooks/useAuth';
import { useCart } from '../hooks/useCart';
import { useToast } from '../hooks/useToast';

export default function ProductCard({ product }) {
  const { isAuthenticated, isAdmin } = useAuth();
  const { addToCart } = useCart();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [adding, setAdding] = useState(false);
  const [justAdded, setJustAdded] = useState(false);

  const inStock = product.stockQuantity > 0;

  const handleAddToCart = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) {
      showToast('Please sign in to add items to your cart.', 'info');
      navigate('/login');
      return;
    }
    if (isAdmin) {
      showToast('Admin accounts cannot place customer orders.', 'info');
      return;
    }
    setAdding(true);
    try {
      await addToCart(product.id, 1);
      setJustAdded(true);
      showToast(`Added "${product.name}" to your cart.`, 'success');
      setTimeout(() => setJustAdded(false), 1500);
    } catch (err) {
      showToast(getErrorMessage(err, 'Could not add item to cart.'), 'error');
    } finally {
      setAdding(false);
    }
  };

  return (
    <div className="group bg-white rounded-xl border border-slate-200 shadow-sm hover:shadow-md transition-all duration-200 flex flex-col overflow-hidden">
      <Link to={`/products/${product.id}`} className="relative block aspect-[4/3] bg-slate-100 overflow-hidden">
        <img
          src={product.imageUrl || FALLBACK_PRODUCT_IMAGE}
          alt={product.name}
          onError={(e) => {
            e.currentTarget.src = FALLBACK_PRODUCT_IMAGE;
          }}
          className="h-full w-full object-cover group-hover:scale-105 transition-transform duration-300"
        />
        {product.categoryName && (
          <span className="absolute top-3 left-3 rounded-md bg-white/90 backdrop-blur px-2.5 py-0.5 text-xs font-medium text-slate-700 border border-slate-200">
            {product.categoryName}
          </span>
        )}
      </Link>

      <div className="p-4 flex flex-col flex-1">
        <Link to={`/products/${product.id}`} className="block mb-1">
          <h3 className="text-sm font-semibold text-slate-900 line-clamp-2 group-hover:text-blue-600 transition-colors">
            {product.name}
          </h3>
        </Link>

        <p className="text-xs text-slate-500 line-clamp-2 mb-3 flex-1">
          {product.description}
        </p>

        <div className="flex items-center justify-between mb-3">
          <span className="text-lg font-bold text-slate-900">
            {formatCurrency(product.price)}
          </span>
          <span
            className={`text-xs font-semibold px-2 py-0.5 rounded-full ${
              inStock
                ? 'bg-emerald-50 text-emerald-700'
                : 'bg-red-50 text-red-700'
            }`}
          >
            {inStock ? `In Stock (${product.stockQuantity})` : 'Out of Stock'}
          </span>
        </div>

        <button
          onClick={handleAddToCart}
          disabled={!inStock || adding}
          className={`w-full inline-flex items-center justify-center gap-2 rounded-lg px-4 py-2 text-sm font-semibold transition-colors ${
            !inStock
              ? 'bg-slate-100 text-slate-400 cursor-not-allowed'
              : justAdded
              ? 'bg-emerald-600 text-white'
              : 'bg-blue-600 text-white hover:bg-blue-700'
          }`}
        >
          {justAdded ? (
            <>
              <Check className="h-4 w-4" />
              Added to Cart
            </>
          ) : (
            <>
              <ShoppingCart className="h-4 w-4" />
              {adding ? 'Adding...' : 'Add to Cart'}
            </>
          )}
        </button>
      </div>
    </div>
  );
}
