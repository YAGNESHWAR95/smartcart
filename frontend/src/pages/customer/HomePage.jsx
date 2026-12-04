import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Sparkles, Tag, ShieldCheck, Truck } from 'lucide-react';
import { productService } from '../../services/productService';
import ProductGrid from '../../components/ProductGrid';
import AIChatWidget from '../../components/AIChatWidget';
import LoadingSpinner from '../../components/LoadingSpinner';

export default function HomePage() {
  const [categories, setCategories] = useState([]);
  const [featured, setFeatured] = useState([]);
  const [latest, setLatest] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadHome() {
      try {
        const [cats, feat, lat] = await Promise.all([
          productService.getCategories(),
          productService.getFeaturedProducts(),
          productService.getLatestProducts()
        ]);
        if (active) {
          setCategories(cats);
          setFeatured(feat);
          setLatest(lat);
        }
      } catch {
        if (active) setError('Unable to load store catalog. Please make sure the backend server is running.');
      } finally {
        if (active) setLoading(false);
      }
    }
    loadHome();
    return () => {
      active = false;
    };
  }, []);

  return (
    <div>
      {/* Hero Banner */}
      <section className="bg-slate-50 border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 lg:py-16 grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
          <div className="lg:col-span-7 space-y-5">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-blue-50 border border-blue-200 px-3 py-1 text-xs font-semibold text-blue-700">
              <Sparkles className="h-3.5 w-3.5" />
              AI-Powered Product Discovery
            </span>
            <h1 className="text-3xl sm:text-4xl lg:text-5xl font-bold tracking-tight text-slate-900 leading-tight">
              Everyday Tech &amp; Essentials, Delivered Simply.
            </h1>
            <p className="text-base sm:text-lg text-slate-600 max-w-2xl">
              Browse electronics, laptops, workspace gear, and travel accessories. Compare products or ask SmartCart AI for personalized recommendations grounded in real-time inventory.
            </p>
            <div className="flex flex-wrap gap-3 pt-1">
              <Link
                to="/products"
                className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-6 py-3 text-sm font-semibold text-white hover:bg-blue-700 transition-colors shadow-sm"
              >
                Shop All Products
                <ArrowRight className="h-4 w-4" />
              </Link>
              <a
                href="#ai-assistant"
                className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-6 py-3 text-sm font-semibold text-slate-700 hover:border-blue-400 hover:text-blue-600 transition-colors"
              >
                Try AI Assistant
              </a>
            </div>
            <div className="flex flex-wrap gap-6 pt-3 text-xs text-slate-500 font-medium">
              <span className="inline-flex items-center gap-1.5">
                <Truck className="h-4 w-4 text-blue-600" /> Free shipping over ₹999
              </span>
              <span className="inline-flex items-center gap-1.5">
                <ShieldCheck className="h-4 w-4 text-blue-600" /> 7-day easy returns
              </span>
            </div>
          </div>

          <div className="lg:col-span-5">
            <div className="rounded-2xl bg-white border border-slate-200 p-6 shadow-sm space-y-4">
              <div className="flex items-center justify-between">
                <span className="text-sm font-semibold text-slate-900">Popular Categories</span>
                <Link to="/products" className="text-xs font-semibold text-blue-600 hover:underline">
                  View all
                </Link>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {categories.slice(0, 4).map((cat) => (
                  <Link
                    key={cat.id}
                    to={`/products?categoryId=${cat.id}`}
                    className="rounded-xl border border-slate-200 p-3.5 hover:border-blue-500 hover:bg-blue-50/40 transition-colors"
                  >
                    <p className="text-sm font-semibold text-slate-900">{cat.name}</p>
                    <p className="text-xs text-slate-500 line-clamp-1 mt-0.5">{cat.description}</p>
                  </Link>
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>

      {loading ? (
        <div className="max-w-7xl mx-auto px-4 py-12">
          <LoadingSpinner label="Loading storefront..." />
        </div>
      ) : error ? (
        <div className="max-w-7xl mx-auto px-4 py-12">
          <div className="rounded-xl border border-red-200 bg-red-50 p-6 text-center text-sm text-red-700">
            {error}
          </div>
        </div>
      ) : (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-14 py-12">
          {/* Categories Section */}
          <section>
            <div className="flex items-center justify-between mb-6">
              <div>
                <h2 className="text-xl sm:text-2xl font-bold text-slate-900">Shop by Category</h2>
                <p className="text-sm text-slate-500">Explore curated collections across our catalog</p>
              </div>
              <Link to="/products" className="text-sm font-semibold text-blue-600 hover:text-blue-700 inline-flex items-center gap-1">
                Browse all <ArrowRight className="h-4 w-4" />
              </Link>
            </div>
            <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4">
              {categories.map((cat) => (
                <Link
                  key={cat.id}
                  to={`/products?categoryId=${cat.id}`}
                  className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm hover:shadow-md hover:border-blue-400 transition-all"
                >
                  <div className="h-9 w-9 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center mb-3">
                    <Tag className="h-4 w-4" />
                  </div>
                  <h3 className="text-sm font-semibold text-slate-900">{cat.name}</h3>
                  <p className="text-xs text-slate-500 line-clamp-2 mt-1">{cat.description}</p>
                </Link>
              ))}
            </div>
          </section>

          {/* Featured Products */}
          <section>
            <div className="flex items-center justify-between mb-6">
              <div>
                <h2 className="text-xl sm:text-2xl font-bold text-slate-900">Featured Products</h2>
                <p className="text-sm text-slate-500">Top picks selected for value and everyday reliability</p>
              </div>
              <Link to="/products" className="text-sm font-semibold text-blue-600 hover:text-blue-700 inline-flex items-center gap-1">
                See all <ArrowRight className="h-4 w-4" />
              </Link>
            </div>
            <ProductGrid products={featured} emptyMessage="No featured products right now." />
          </section>

          {/* Latest Products */}
          <section>
            <div className="flex items-center justify-between mb-6">
              <div>
                <h2 className="text-xl sm:text-2xl font-bold text-slate-900">Latest Arrivals</h2>
                <p className="text-sm text-slate-500">Freshly added items across all categories</p>
              </div>
              <Link to="/products?sort=newest" className="text-sm font-semibold text-blue-600 hover:text-blue-700 inline-flex items-center gap-1">
                View newest <ArrowRight className="h-4 w-4" />
              </Link>
            </div>
            <ProductGrid products={latest} emptyMessage="No products available yet." />
          </section>

          {/* Embedded AI Shopping Assistant Section */}
          <section id="ai-assistant" className="rounded-2xl bg-slate-50 border border-slate-200 p-6 lg:p-10 grid grid-cols-1 lg:grid-cols-12 gap-8 items-center">
            <div className="lg:col-span-5 space-y-4">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-indigo-50 border border-indigo-200 px-3 py-1 text-xs font-semibold text-indigo-700">
                <Sparkles className="h-3.5 w-3.5" />
                Powered by Spring AI &amp; MongoDB
              </span>
              <h2 className="text-2xl sm:text-3xl font-bold text-slate-900">
                Not sure what to pick? Ask SmartCart AI.
              </h2>
              <p className="text-sm text-slate-600 leading-relaxed">
                Ask natural-language questions like &ldquo;Suggest a laptop bag under 2000 rupees&rdquo;, &ldquo;Compare smartphones&rdquo;, or &ldquo;What is the return policy?&rdquo;. Every answer is grounded strictly in live catalog records.
              </p>
              <ul className="space-y-2 text-sm text-slate-700">
                <li>• Real-time prices &amp; stock availability from MongoDB</li>
                <li>• Side-by-side product comparisons</li>
                <li>• Instant shipping, warranty &amp; return policy answers</li>
              </ul>
            </div>
            <div className="lg:col-span-7">
              <AIChatWidget embedded />
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
