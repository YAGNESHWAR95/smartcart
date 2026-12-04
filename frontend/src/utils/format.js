export function formatCurrency(amount) {
  const num = Number(amount ?? 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(num);
}

export function formatDate(dateString) {
  if (!dateString) return '—';
  return new Intl.DateTimeFormat('en-IN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(dateString));
}

export const FALLBACK_PRODUCT_IMAGE =
  "data:image/svg+xml;utf8," +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="300" viewBox="0 0 400 300">
      <rect width="400" height="300" fill="#f1f5f9"/>
      <rect x="145" y="95" width="110" height="90" rx="12" fill="#e2e8f0" stroke="#cbd5e1" stroke-width="2"/>
      <circle cx="178" cy="126" r="10" fill="#94a3b8"/>
      <path d="M158 170l28-28 20 18 16-14 20 24z" fill="#94a3b8"/>
      <text x="200" y="218" text-anchor="middle" font-family="Inter, sans-serif" font-size="14" fill="#64748b">SmartCart Product</text>
    </svg>`
  );

export function getErrorMessage(error, fallback = 'Something went wrong. Please try again.') {
  const data = error?.response?.data;
  if (data?.validationErrors) {
    const firstFieldError = Object.values(data.validationErrors)[0];
    if (firstFieldError) return firstFieldError;
  }
  return data?.message || error?.message || fallback;
}
