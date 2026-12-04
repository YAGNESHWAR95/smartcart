import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { CheckCircle2, Package, ArrowRight } from 'lucide-react';
import { orderService } from '../../services/orderService';
import { formatCurrency, formatDate, getErrorMessage } from '../../utils/format';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';

export default function OrderConfirmationPage() {
  const { id } = useParams();
  const location = useLocation();
  const [order, setOrder] = useState(location.state?.order || null);
  const [loading, setLoading] = useState(!location.state?.order);
  const [error, setError] = useState('');

  useEffect(() => {
    if (order) return;
    let active = true;
    orderService
      .getOrderById(id)
      .then((data) => {
        if (active) setOrder(data);
      })
      .catch((err) => {
        if (active) setError(getErrorMessage(err, 'Unable to load order details.'));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [id, order]);

  if (loading) return <LoadingSpinner label="Loading order confirmation..." />;
  if (error || !order) {
    return (
      <div className="max-w-xl mx-auto px-4 py-12 text-center text-red-600">
        {error || 'Order not found.'}
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto px-4 sm:px-6 py-10">
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-8 text-center">
        <div className="h-14 w-14 rounded-full bg-emerald-100 text-emerald-600 flex items-center justify-center mx-auto mb-4">
          <CheckCircle2 className="h-8 w-8" />
        </div>
        <h1 className="text-2xl font-bold text-slate-900">Thank you! Your order is placed.</h1>
        <p className="text-sm text-slate-600 mt-1">
          Order Number: <span className="font-mono font-bold text-slate-900">{order.orderNumber}</span>
        </p>
        <div className="mt-3 flex justify-center">
          <StatusBadge status={order.status} />
        </div>

        <div className="mt-8 text-left rounded-xl border border-slate-200 bg-slate-50 p-5 space-y-3 text-sm">
          <div className="flex justify-between">
            <span className="text-slate-500">Order Date</span>
            <span className="font-medium text-slate-900">{formatDate(order.createdAt)}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Payment Method</span>
            <span className="font-medium text-slate-900">{order.paymentMethod}</span>
          </div>
          <div className="flex justify-between gap-4">
            <span className="text-slate-500 shrink-0">Shipping Address</span>
            <span className="font-medium text-slate-900 text-right">{order.shippingAddress}</span>
          </div>
          <div className="flex justify-between border-t border-slate-200 pt-3 text-base font-bold text-slate-900">
            <span>Total Paid / Due</span>
            <span>{formatCurrency(order.total)}</span>
          </div>
        </div>

        <div className="mt-8 flex flex-wrap justify-center gap-3">
          <Link
            to={`/orders/${order.id}`}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-5 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50"
          >
            <Package className="h-4 w-4" />
            View Order Details
          </Link>
          <Link
            to="/products"
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-blue-700"
          >
            Continue Shopping <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      </div>
    </div>
  );
}
