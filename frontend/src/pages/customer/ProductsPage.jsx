import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { productService } from '../../services/productService';
import FilterSidebar from '../../components/FilterSidebar';
import ProductGrid from '../../components/ProductGrid';
import LoadingSpinner from '../../components/LoadingSpinner';
import { ChevronLeft, ChevronRight } from 'lucide-react';

export default function ProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [categories, setCategories] = useState([]);
  const [pageData, setPageData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, last: true });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const query = searchParams.get('query') || '';
  const categoryId = searchParams.get('categoryId') || '';
  const minPrice = searchParams.get('minPrice') || '';
  const maxPrice = searchParams.get('maxPrice') || '';
  const sort = searchParams.get('sort') || 'newest';
  const page = Number(searchParams.get('page') || 0);

  useEffect(() => {
    productService.getCategories().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    let active = true;
    async function loadProducts() {
      setLoading(true);
      setError('');
      try {
        const data = await productService.getProducts({
          query,
          categoryId,
          minPrice,
          maxPrice,
          sort,
          page,
          size: 12
        });
        if (active) setPageData(data);
      } catch (err) {
        if (active) setError(err?.response?.data?.message || 'Failed to load products.');
      } finally {
        if (active) setLoading(false);
      }
    }
    loadProducts();
    return () => {
      active = false;
    };
  }, [query, categoryId, minPrice, maxPrice, sort, page]);

  const updateParam = (key, value) => {
    const next = new URLSearchParams(searchParams);
    if (value === '' || value === null || value === undefined) {
      next.delete(key);
    } else {
      next.set(key, String(value));
    }
    if (key !== 'page') {
      next.set('page', '0');
    }
    setSearchParams(next);
  };

  const resetFilters = () => {
    setSearchParams({});
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">
            {query ? `Search results for "${query}"` : 'All Products'}
          </h1>
          <p className="text-sm text-slate-500">
            Showing {pageData.content.length} of {pageData.totalElements} active products
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        <div className="lg:col-span-3">
          <FilterSidebar
            categories={categories}
            selectedCategory={categoryId}
            minPrice={minPrice}
            maxPrice={maxPrice}
            sort={sort}
            onCategoryChange={(val) => updateParam('categoryId', val)}
            onPriceChange={(field, val) => updateParam(field, val)}
            onSortChange={(val) => updateParam('sort', val)}
            onReset={resetFilters}
          />
        </div>

        <div className="lg:col-span-9 space-y-6">
          {loading ? (
            <LoadingSpinner label="Loading products..." />
          ) : error ? (
            <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
              {error}
            </div>
          ) : (
            <>
              <ProductGrid
                products={pageData.content}
                emptyMessage="No products match your selected filters."
              />

              {pageData.totalPages > 1 && (
                <div className="flex items-center justify-between pt-4 border-t border-slate-200">
                  <button
                    type="button"
                    disabled={page <= 0}
                    onClick={() => updateParam('page', page - 1)}
                    className="inline-flex items-center gap-1 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40"
                  >
                    <ChevronLeft className="h-4 w-4" />
                    Previous
                  </button>
                  <span className="text-sm text-slate-600">
                    Page {page + 1} of {pageData.totalPages}
                  </span>
                  <button
                    type="button"
                    disabled={pageData.last}
                    onClick={() => updateParam('page', page + 1)}
                    className="inline-flex items-center gap-1 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40"
                  >
                    Next
                    <ChevronRight className="h-4 w-4" />
                  </button>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
