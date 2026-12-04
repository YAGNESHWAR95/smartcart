import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CreditCard, ShieldCheck } from 'lucide-react';
import { useCart } from '../../hooks/useCart';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { orderService } from '../../services/orderService';
import { formatCurrency, getErrorMessage } from '../../utils/format';

export default function CheckoutPage() {
  const { cart, clearLocalCart } = useCart();
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [shippingAddress, setShippingAddress] = useState('');
  const [contactPhone, setContactPhone] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('COD');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const items = cart?.items || [];

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (shippingAddress.trim().length < 10) {
      setError('Please enter a complete shipping address (at least 10 characters).');
      return;
    }

    setSubmitting(true);
    try {
      const order = await orderService.checkout({
        shippingAddress: shippingAddress.trim(),
        contactPhone: contactPhone.trim(),
        paymentMethod
      });
      clearLocalCart();
      showToast(`Order ${order.orderNumber} placed successfully!`, 'success');
      navigate(`/orders/${order.id}/confirmation`, { state: { order }, replace: true });
    } catch (err) {
      setError(getErrorMessage(err, 'Checkout failed. Please review your cart and try again.'));
    } finally {
      setSubmitting(false);
    }
  };

  if (items.length === 0) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-14 text-center space-y-4">
        <h1 className="text-2xl font-bold text-slate-900">Your cart is empty</h1>
        <p className="text-sm text-slate-500">Add products to your cart before proceeding to checkout.</p>
        <Link to="/products" className="inline-block rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white">
          Continue Shopping
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-2xl font-bold text-slate-900 mb-6">Checkout</h1>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        <form onSubmit={handleSubmit} className="lg:col-span-7 bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-5">
          <div>
            <h2 className="text-lg font-bold text-slate-900">Delivery &amp; Contact Details</h2>
            <p className="text-xs text-slate-500 mt-0.5">Ordering as {user?.fullName} ({user?.email})</p>
          </div>

          {error && (
            <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
              {error}
            </div>
          )}

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Contact Phone Number</label>
            <input
              type="tel"
              required
              value={contactPhone}
              onChange={(e) => setContactPhone(e.target.value)}
              placeholder="+91 98765 43210"
              className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-100"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Shipping Address</label>
            <textarea
              rows={3}
              required
              minLength={10}
              value={shippingAddress}
              onChange={(e) => setShippingAddress(e.target.value)}
              placeholder="House/Flat No, Street, City, State, PIN Code"
              className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-100"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-2">
              Demo Payment Option
            </label>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
              {[
                { id: 'COD', label: 'Cash on Delivery', desc: 'Pay on delivery' },
                { id: 'DEMO_CARD', label: 'Demo Card', desc: 'Simulated card' },
                { id: 'DEMO_UPI', label: 'Demo UPI', desc: 'Simulated UPI' }
              ].map((opt) => (
                <label
                  key={opt.id}
                  className={`cursor-pointer rounded-xl border p-3.5 transition-colors ${
                    paymentMethod === opt.id
                      ? 'border-blue-600 bg-blue-50/50'
                      : 'border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <input
                    type="radio"
                    name="paymentMethod"
                    value={opt.id}
                    checked={paymentMethod === opt.id}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                    className="sr-only"
                  />
                  <p className="text-sm font-semibold text-slate-900">{opt.label}</p>
                  <p className="text-xs text-slate-500 mt-0.5">{opt.desc}</p>
                </label>
              ))}
            </div>
            <p className="text-xs text-slate-500 mt-2 flex items-center gap-1.5">
              <ShieldCheck className="h-3.5 w-3.5 text-blue-600" />
              Demo checkout only. No real payment credentials are collected or charged.
            </p>
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-6 py-3 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50 transition-colors"
          >
            <CreditCard className="h-4 w-4" />
            {submitting ? 'Placing Order...' : `Place Order (${formatCurrency(cart.total)})`}
          </button>
        </form>

        <div className="lg:col-span-5 bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-4">
          <h2 className="text-lg font-bold text-slate-900 border-b border-slate-100 pb-3">
            Items in Your Order
          </h2>
          <div className="divide-y divide-slate-100 max-h-80 overflow-y-auto">
            {items.map((item) => (
              <div key={item.productId} className="py-3 flex justify-between gap-3 text-sm">
                <div>
                  <p className="font-medium text-slate-900">{item.productName}</p>
                  <p className="text-xs text-slate-500">
                    Qty: {item.quantity} × {formatCurrency(item.unitPrice)}
                  </p>
                </div>
                <span className="font-semibold text-slate-900 shrink-0">
                  {formatCurrency(item.lineTotal)}
                </span>
              </div>
            ))}
          </div>
          <div className="border-t border-slate-200 pt-3 space-y-2 text-sm">
            <div className="flex justify-between text-slate-600">
              <span>Subtotal</span>
              <span>{formatCurrency(cart.subtotal)}</span>
            </div>
            <div className="flex justify-between text-slate-600">
              <span>Shipping Fee</span>
              <span>{Number(cart.shippingFee) === 0 ? 'FREE' : formatCurrency(cart.shippingFee)}</span>
            </div>
            <div className="flex justify-between text-base font-bold text-slate-900 pt-2 border-t border-slate-100">
              <span>Total</span>
              <span>{formatCurrency(cart.total)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
