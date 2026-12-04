import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingBag, ArrowRight } from 'lucide-react';
import { useCart } from '../../hooks/useCart';
import { useToast } from '../../hooks/useToast';
import { formatCurrency, getErrorMessage } from '../../utils/format';
import CartItem from '../../components/CartItem';
import LoadingSpinner from '../../components/LoadingSpinner';

export default function CartPage() {
  const { cart, cartLoading, updateItemQuantity, removeItem } = useCart();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [busy, setBusy] = useState(false);

  const handleUpdateQuantity = async (productId, quantity) => {
    setBusy(true);
    try {
      await updateItemQuantity(productId, quantity);
    } catch (err) {
      showToast(getErrorMessage(err, 'Could not update quantity.'), 'error');
    } finally {
      setBusy(false);
    }
  };

  const handleRemove = async (productId) => {
    setBusy(true);
    try {
      await removeItem(productId);
      showToast('Item removed from cart.', 'info');
    } catch (err) {
      showToast(getErrorMessage(err, 'Could not remove item.'), 'error');
    } finally {
      setBusy(false);
    }
  };

  if (cartLoading) return <LoadingSpinner label="Loading your shopping cart..." />;

  const items = cart?.items || [];
  const hasUnavailable = items.some((i) => !i.available);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-2xl font-bold text-slate-900 mb-6">Shopping Cart</h1>

      {items.length === 0 ? (
        <div className="rounded-2xl border border-slate-200 bg-white py-16 px-6 text-center shadow-sm">
          <ShoppingBag className="h-12 w-12 text-slate-300 mx-auto mb-3" />
          <h2 className="text-lg font-semibold text-slate-900">Your SmartCart is empty</h2>
          <p className="text-sm text-slate-500 mt-1 mb-6">
            Explore our catalog to find great deals on electronics, office gear, and accessories.
          </p>
          <Link
            to="/products"
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-blue-700"
          >
            Browse Products <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
          <div className="lg:col-span-8 space-y-4">
            {items.map((item) => (
              <CartItem
                key={item.productId}
                item={item}
                busy={busy}
                onUpdateQuantity={handleUpdateQuantity}
                onRemove={handleRemove}
              />
            ))}
          </div>

          <div className="lg:col-span-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm space-y-4">
            <h2 className="text-lg font-bold text-slate-900 border-b border-slate-100 pb-3">
              Order Summary
            </h2>
            <div className="space-y-2.5 text-sm">
              <div className="flex justify-between text-slate-600">
                <span>Items ({cart.totalItems})</span>
                <span className="font-medium text-slate-900">{formatCurrency(cart.subtotal)}</span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>Estimated Shipping</span>
                <span className="font-medium text-slate-900">
                  {Number(cart.shippingFee) === 0 ? 'FREE' : formatCurrency(cart.shippingFee)}
                </span>
              </div>
              <div className="border-t border-slate-200 pt-3 flex justify-between text-base font-bold text-slate-900">
                <span>Estimated Total</span>
                <span>{formatCurrency(cart.total)}</span>
              </div>
            </div>

            {hasUnavailable && (
              <p className="text-xs text-red-600 bg-red-50 border border-red-200 rounded-lg p-2.5">
                Some items exceed available stock or are unavailable. Please adjust quantities before checkout.
              </p>
            )}

            <button
              type="button"
              disabled={hasUnavailable}
              onClick={() => navigate('/checkout')}
              className="w-full inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-40 transition-colors"
            >
              Proceed to Checkout <ArrowRight className="h-4 w-4" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
