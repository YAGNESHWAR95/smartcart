import { createContext, useCallback, useEffect, useState } from 'react';
import { cartService } from '../services/cartService';
import { useAuth } from '../hooks/useAuth';

export const CartContext = createContext(null);

const EMPTY_CART = {
  id: null,
  items: [],
  totalItems: 0,
  subtotal: 0,
  shippingFee: 0,
  total: 0
};

export function CartProvider({ children }) {
  const { isAuthenticated, isAdmin } = useAuth();
  const [cart, setCart] = useState(EMPTY_CART);
  const [cartLoading, setCartLoading] = useState(false);

  const refreshCart = useCallback(async () => {
    if (!isAuthenticated || isAdmin) {
      setCart(EMPTY_CART);
      return;
    }
    setCartLoading(true);
    try {
      const data = await cartService.getCart();
      setCart(data);
    } catch {
      setCart(EMPTY_CART);
    } finally {
      setCartLoading(false);
    }
  }, [isAuthenticated, isAdmin]);

  useEffect(() => {
    refreshCart();
  }, [refreshCart]);

  const addToCart = async (productId, quantity = 1) => {
    const updated = await cartService.addItem(productId, quantity);
    setCart(updated);
    return updated;
  };

  const updateItemQuantity = async (productId, quantity) => {
    const updated = await cartService.updateQuantity(productId, quantity);
    setCart(updated);
    return updated;
  };

  const removeItem = async (productId) => {
    const updated = await cartService.removeItem(productId);
    setCart(updated);
    return updated;
  };

  const clearLocalCart = () => setCart(EMPTY_CART);

  return (
    <CartContext.Provider
      value={{
        cart,
        cartLoading,
        refreshCart,
        addToCart,
        updateItemQuantity,
        removeItem,
        clearLocalCart
      }}
    >
      {children}
    </CartContext.Provider>
  );
}
