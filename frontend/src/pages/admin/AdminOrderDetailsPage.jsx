import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { adminService } from '../../services/adminService';
import { useToast } from '../../hooks/useToast';
import { formatCurrency, formatDate, getErrorMessage } from '../../utils/format';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';

export default function AdminOrderDetailsPage() {
  const { id } = useParams();
  const { showToast } = useToast();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    let active = true;
    adminService
      .getOrderById(id)
      .then((data) => {
        if (active) setOrder(data);
      })
      .catch((err) => {
        showToast(getErrorMessage(err, 'Unable to load order.'), 'error');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [id, showToast]);

  const handleStatusChange = async (nextStatus) => {
    setUpdating(true);
    try {
      const updated = await adminService.updateOrderStatus(id, nextStatus);
      setOrder(updated);
      showToast(`Order status updated to ${updated.status}.`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err, 'Could not update status.'), 'error');
    } finally {
      setUpdating(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading order details..." />;
  if (!order) return <p className="text-red-600">Order not found.</p>;

  const nextStatuses = order.allowedNextStatuses || [];

  return (
    <div className="max-w-4xl space-y-6">
      <Link to="/admin/orders" className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-indigo-600">
        <ArrowLeft className="h-4 w-4" /> Back to Orders
      </Link>

      <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 pb-4">
          <div>
            <h1 className="text-xl font-bold text-slate-900">
              Order <span className="font-mono">{order.orderNumber}</span>
            </h1>
            <p className="text-xs text-slate-500 mt-1">Placed on {formatDate(order.createdAt)}</p>
          </div>
          <StatusBadge status={order.status} />
        </div>

        <div className="rounded-xl bg-slate-50 border border-slate-200 p-4 flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">Update Order Status</p>
            <p className="text-xs text-slate-600 mt-0.5">
              {nextStatuses.length > 0
                ? 'Choose a valid next fulfillment state:'
                : 'This order is in a terminal state and cannot transition further.'}
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            {nextStatuses.map((status) => (
              <button
                key={status}
                type="button"
                disabled={updating}
                onClick={() => handleStatusChange(status)}
                className={`rounded-lg px-3.5 py-2 text-xs font-semibold transition-colors ${
                  status === 'CANCELLED'
                    ? 'border border-red-300 bg-white text-red-600 hover:bg-red-50'
                    : 'bg-indigo-600 text-white hover:bg-indigo-700'
                }`}
              >
                Mark {status}
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
          <div className="rounded-xl border border-slate-200 p-4">
            <p className="text-xs font-semibold uppercase text-slate-500 mb-1">Customer</p>
            <p className="font-semibold text-slate-900">{order.customerName}</p>
            <p className="text-slate-600">{order.customerEmail}</p>
            <p className="text-slate-600">Phone: {order.contactPhone}</p>
          </div>
          <div className="rounded-xl border border-slate-200 p-4">
            <p className="text-xs font-semibold uppercase text-slate-500 mb-1">Shipping &amp; Payment</p>
            <p className="text-slate-800">{order.shippingAddress}</p>
            <p className="text-slate-600 mt-1">Payment: {order.paymentMethod}</p>
          </div>
        </div>

        <div>
          <h2 className="text-sm font-semibold uppercase tracking-wider text-slate-500 mb-3">Items</h2>
          <div className="divide-y divide-slate-200 border border-slate-200 rounded-xl overflow-hidden">
            {order.items.map((item, idx) => (
              <div key={`${item.productId}-${idx}`} className="p-4 flex justify-between items-center text-sm">
                <div>
                  <p className="font-semibold text-slate-900">{item.productName}</p>
                  <p className="text-xs text-slate-500">
                    {formatCurrency(item.unitPrice)} × {item.quantity}
                  </p>
                </div>
                <span className="font-bold text-slate-900">{formatCurrency(item.lineTotal)}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="border-t border-slate-200 pt-4 space-y-2 text-sm max-w-xs ml-auto">
          <div className="flex justify-between text-slate-600">
            <span>Subtotal</span>
            <span>{formatCurrency(order.subtotal)}</span>
          </div>
          <div className="flex justify-between text-slate-600">
            <span>Shipping Fee</span>
            <span>{Number(order.shippingFee) === 0 ? 'FREE' : formatCurrency(order.shippingFee)}</span>
          </div>
          <div className="flex justify-between text-base font-bold text-slate-900 pt-2 border-t border-slate-100">
            <span>Total</span>
            <span>{formatCurrency(order.total)}</span>
          </div>
        </div>
      </div>
    </div>
  );
}
