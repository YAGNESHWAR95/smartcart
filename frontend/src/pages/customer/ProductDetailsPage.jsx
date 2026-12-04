import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Minus, Plus, ShoppingCart, ShieldCheck, Truck } from 'lucide-react';
import { productService } from '../../services/productService';
import { useAuth } from '../../hooks/useAuth';
import { useCart } from '../../hooks/useCart';
import { useToast } from '../../hooks/useToast';
import { FALLBACK_PRODUCT_IMAGE, formatCurrency, getErrorMessage } from '../../utils/format';
import LoadingSpinner from '../../components/LoadingSpinner';

export default function ProductDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, isAdmin } = useAuth();
  const { addToCart } = useCart();
  const { showToast } = useToast();

  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [adding, setAdding] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function fetchProduct() {
      setLoading(true);
      setError('');
      try {
        const data = await productService.getProductById(id);
        if (active) setProduct(data);
      } catch (err) {
        if (active) setError(getErrorMessage(err, 'Product not found.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    fetchProduct();
    return () => {
      active = false;
    };
  }, [id]);

  const handleAddToCart = async () => {
    if (!isAuthenticated) {
      showToast('Please sign in to add items to your cart.', 'info');
      navigate('/login');
      return;
    }
    if (isAdmin) {
      showToast('Admin accounts cannot add items to customer carts.', 'info');
      return;
    }
    setAdding(true);
    try {
      await addToCart(product.id, quantity);
      showToast(`Added ${quantity} × "${product.name}" to cart.`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err, 'Failed to add to cart.'), 'error');
    } finally {
      setAdding(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading product details..." />;

  if (error || !product) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12 text-center space-y-4">
        <p className="text-red-600 font-medium">{error || 'Product not found.'}</p>
        <Link to="/products" className="inline-flex items-center gap-2 text-sm font-semibold text-blue-600 hover:underline">
          <ArrowLeft className="h-4 w-4" /> Back to products
        </Link>
      </div>
    );
  }

  const inStock = product.stockQuantity > 0;

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <Link to="/products" className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-blue-600 mb-6">
        <ArrowLeft className="h-4 w-4" />
        Back to Products
      </Link>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 lg:p-10 grid grid-cols-1 lg:grid-cols-12 gap-10">
        <div className="lg:col-span-6">
          <div className="aspect-[4/3] rounded-xl overflow-hidden bg-slate-100 border border-slate-200">
            <img
              src={product.imageUrl || FALLBACK_PRODUCT_IMAGE}
              alt={product.name}
              onError={(e) => {
                e.currentTarget.src = FALLBACK_PRODUCT_IMAGE;
              }}
              className="h-full w-full object-cover"
            />
          </div>
        </div>

        <div className="lg:col-span-6 flex flex-col space-y-5">
          <div>
            <Link
              to={`/products?categoryId=${product.categoryId}`}
              className="inline-block rounded-full bg-blue-50 px-3 py-1 text-xs font-semibold text-blue-700 mb-2"
            >
              {product.categoryName}
            </Link>
            <h1 className="text-2xl sm:text-3xl font-bold text-slate-900">{product.name}</h1>
          </div>

          <div className="flex items-baseline gap-4">
            <span className="text-3xl font-bold text-slate-900">{formatCurrency(product.price)}</span>
            <span
              className={`text-xs font-semibold px-2.5 py-1 rounded-full ${
                inStock ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-700'
              }`}
            >
              {inStock ? `In Stock (${product.stockQuantity} available)` : 'Out of Stock'}
            </span>
          </div>

          <p className="text-sm sm:text-base text-slate-600 leading-relaxed border-t border-b border-slate-100 py-4">
            {product.description}
          </p>

          {inStock && (
            <div className="flex flex-wrap items-center gap-4">
              <div className="flex items-center gap-2">
                <span className="text-sm font-medium text-slate-700">Quantity:</span>
                <div className="inline-flex items-center rounded-lg border border-slate-300 bg-slate-50">
                  <button
                    type="button"
                    disabled={quantity <= 1}
                    onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                    className="p-2 text-slate-600 hover:text-slate-900 disabled:opacity-40"
                    aria-label="Decrease quantity"
                  >
                    <Minus className="h-4 w-4" />
                  </button>
                  <span className="px-4 text-sm font-semibold text-slate-900">{quantity}</span>
                  <button
                    type="button"
                    disabled={quantity >= product.stockQuantity}
                    onClick={() => setQuantity((q) => Math.min(product.stockQuantity, q + 1))}
                    className="p-2 text-slate-600 hover:text-slate-900 disabled:opacity-40"
                    aria-label="Increase quantity"
                  >
                    <Plus className="h-4 w-4" />
                  </button>
                </div>
              </div>

              <button
                type="button"
                onClick={handleAddToCart}
                disabled={adding}
                className="flex-1 min-w-[200px] inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-6 py-3 text-sm font-semibold text-white hover:bg-blue-700 transition-colors"
              >
                <ShoppingCart className="h-4 w-4" />
                {adding ? 'Adding to Cart...' : 'Add to Cart'}
              </button>
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 text-xs text-slate-600">
            <div className="flex items-center gap-2 rounded-lg bg-slate-50 p-3 border border-slate-200">
              <Truck className="h-4 w-4 text-blue-600 shrink-0" />
              <span>Free shipping on orders ≥ ₹999</span>
            </div>
            <div className="flex items-center gap-2 rounded-lg bg-slate-50 p-3 border border-slate-200">
              <ShieldCheck className="h-4 w-4 text-blue-600 shrink-0" />
              <span>7-day return &amp; 1-year warranty</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
