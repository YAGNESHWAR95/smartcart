import { Link } from 'react-router-dom';
import { ShoppingBag, ShieldCheck, Truck, RotateCcw } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="bg-slate-900 text-slate-300 mt-16">
      <div className="border-b border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="flex items-center gap-3">
            <Truck className="h-8 w-8 text-blue-400 shrink-0" />
            <div>
              <p className="text-sm font-semibold text-white">Free Shipping Over ₹999</p>
              <p className="text-xs text-slate-400">Flat ₹50 standard delivery on smaller orders</p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <RotateCcw className="h-8 w-8 text-blue-400 shrink-0" />
            <div>
              <p className="text-sm font-semibold text-white">7-Day Easy Returns</p>
              <p className="text-xs text-slate-400">Hassle-free returns on unused items</p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <ShieldCheck className="h-8 w-8 text-blue-400 shrink-0" />
            <div>
              <p className="text-sm font-semibold text-white">Verified Quality & Support</p>
              <p className="text-xs text-slate-400">AI-assisted product discovery grounded in catalog data</p>
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
        <div>
          <div className="flex items-center gap-2 text-white mb-3">
            <ShoppingBag className="h-5 w-5 text-blue-400" />
            <span className="text-lg font-bold">SmartCart</span>
          </div>
          <p className="text-sm text-slate-400 leading-relaxed">
            Your everyday online shopping destination powered by Spring Boot, MongoDB, React, and Spring AI.
          </p>
        </div>

        <div>
          <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">Shop</h3>
          <ul className="space-y-2 text-sm">
            <li><Link to="/products" className="hover:text-white transition-colors">All Products</Link></li>
            <li><Link to="/products?sort=newest" className="hover:text-white transition-colors">New Arrivals</Link></li>
            <li><Link to="/products?sort=price_asc" className="hover:text-white transition-colors">Best Value</Link></li>
          </ul>
        </div>

        <div>
          <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">Account</h3>
          <ul className="space-y-2 text-sm">
            <li><Link to="/login" className="hover:text-white transition-colors">Customer Login</Link></li>
            <li><Link to="/register" className="hover:text-white transition-colors">Create Account</Link></li>
            <li><Link to="/orders" className="hover:text-white transition-colors">My Orders</Link></li>
            <li><Link to="/cart" className="hover:text-white transition-colors">Shopping Cart</Link></li>
          </ul>
        </div>

        <div>
          <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">Store Info</h3>
          <ul className="space-y-2 text-sm text-slate-400">
            <li>7-Day Return Policy</li>
            <li>3–5 Day Standard Delivery</li>
            <li><Link to="/admin/login" className="hover:text-white transition-colors">Admin Portal</Link></li>
          </ul>
        </div>
      </div>

      <div className="border-t border-slate-800 py-4 text-center text-xs text-slate-500">
        © {new Date().getFullYear()} SmartCart E-Commerce Management System. Built with Java 21, Spring Boot, MongoDB &amp; Spring AI.
      </div>
    </footer>
  );
}
