import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, Edit2, Search, CheckCircle2, XCircle } from 'lucide-react';
import { adminService } from '../../services/adminService';
import { useToast } from '../../hooks/useToast';
import { FALLBACK_PRODUCT_IMAGE, formatCurrency, getErrorMessage } from '../../utils/format';
import LoadingSpinner from '../../components/LoadingSpinner';

export default function AdminProductsPage() {
  const { showToast } = useToast();
  const [pageData, setPageData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, last: true });
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [stockDrafts, setStockDrafts] = useState({});

  const loadProducts = useCallback(async (search = '') => {
    setLoading(true);
    try {
      const data = await adminService.getProducts({ query: search, page: 0, size: 50 });
      setPageData(data);
      const drafts = {};
      data.content.forEach((p) => {
        drafts[p.id] = p.stockQuantity;
      });
      setStockDrafts(drafts);
    } catch (err) {
      showToast(getErrorMessage(err, 'Failed to load products.'), 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast]);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  const handleSearch = (e) => {
    e.preventDefault();
    loadProducts(query);
  };

  const handleSaveStock = async (productId) => {
    const qty = Number(stockDrafts[productId]);
    if (Number.isNaN(qty) || qty < 0) {
      showToast('Stock must be 0 or greater.', 'error');
      return;
    }
    try {
      const updated = await adminService.updateStock(productId, qty);
      setPageData((prev) => ({
        ...prev,
        content: prev.content.map((p) => (p.id === productId ? updated : p))
      }));
      showToast(`Updated stock for "${updated.name}".`, 'success');
    } catch (err) {
      showToast(getErrorMessage(err, 'Failed to update stock.'), 'error');
    }
  };

  const handleToggleActive = async (product) => {
    try {
      const updated = await adminService.setProductStatus(product.id, !product.active);
      setPageData((prev) => ({
        ...prev,
        content: prev.content.map((p) => (p.id === product.id ? updated : p))
      }));
      showToast(
        `${updated.name} ${updated.active ? 'activated' : 'deactivated'}.`,
        'success'
      );
    } catch (err) {
      showToast(getErrorMessage(err, 'Failed to update product status.'), 'error');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Product &amp; Inventory Management</h1>
          <p className="text-sm text-slate-500">Add, edit, deactivate products, and adjust stock quantities</p>
        </div>
        <Link
          to="/admin/products/new"
          className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-indigo-700"
        >
          <Plus className="h-4 w-4" />
          Add Product
        </Link>
      </div>

      <form onSubmit={handleSearch} className="flex gap-2 max-w-md">
        <div className="relative flex-1">
          <Search className="h-4 w-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search products by name..."
            className="w-full rounded-lg border border-slate-300 bg-white pl-9 pr-3 py-2 text-sm focus:border-indigo-600 focus:outline-none"
          />
        </div>
        <button
          type="submit"
          className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-800"
        >
          Search
        </button>
      </form>

      {loading ? (
        <LoadingSpinner label="Loading products..." />
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500 border-b border-slate-200">
                <tr>
                  <th className="px-5 py-3">Product</th>
                  <th className="px-5 py-3">Category</th>
                  <th className="px-5 py-3">Price</th>
                  <th className="px-5 py-3">Inventory</th>
                  <th className="px-5 py-3">Status</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {pageData.content.map((product) => (
                  <tr key={product.id} className="hover:bg-slate-50">
                    <td className="px-5 py-3.5">
                      <div className="flex items-center gap-3">
                        <img
                          src={product.imageUrl || FALLBACK_PRODUCT_IMAGE}
                          alt={product.name}
                          onError={(e) => {
                            e.currentTarget.src = FALLBACK_PRODUCT_IMAGE;
                          }}
                          className="h-11 w-11 rounded-lg object-cover bg-slate-100 border border-slate-200 shrink-0"
                        />
                        <div>
                          <p className="font-semibold text-slate-900 line-clamp-1">{product.name}</p>
                          <p className="text-xs text-slate-500">{product.featured ? 'Featured' : 'Standard'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-5 py-3.5 text-slate-600">{product.categoryName}</td>
                    <td className="px-5 py-3.5 font-semibold text-slate-900">{formatCurrency(product.price)}</td>
                    <td className="px-5 py-3.5">
                      <div className="flex items-center gap-2">
                        <input
                          type="number"
                          min="0"
                          value={stockDrafts[product.id] ?? product.stockQuantity}
                          onChange={(e) =>
                            setStockDrafts((prev) => ({ ...prev, [product.id]: e.target.value }))
                          }
                          className="w-20 rounded-lg border border-slate-300 px-2.5 py-1 text-sm focus:border-indigo-600 focus:outline-none"
                        />
                        <button
                          type="button"
                          onClick={() => handleSaveStock(product.id)}
                          className="rounded-lg bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-700 hover:bg-indigo-50 hover:text-indigo-700"
                        >
                          Save
                        </button>
                      </div>
                    </td>
                    <td className="px-5 py-3.5">
                      <span
                        className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                          product.active
                            ? 'bg-emerald-50 text-emerald-700'
                            : 'bg-slate-100 text-slate-600'
                        }`}
                      >
                        {product.active ? <CheckCircle2 className="h-3.5 w-3.5" /> : <XCircle className="h-3.5 w-3.5" />}
                        {product.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="px-5 py-3.5 text-right space-x-2 whitespace-nowrap">
                      <Link
                        to={`/admin/products/${product.id}/edit`}
                        className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-2.5 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50"
                      >
                        <Edit2 className="h-3.5 w-3.5" /> Edit
                      </Link>
                      <button
                        type="button"
                        onClick={() => handleToggleActive(product)}
                        className={`rounded-lg px-2.5 py-1.5 text-xs font-semibold border ${
                          product.active
                            ? 'border-red-200 text-red-600 hover:bg-red-50'
                            : 'border-emerald-200 text-emerald-700 hover:bg-emerald-50'
                        }`}
                      >
                        {product.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
