export function formatRelativeOrDate(iso: string | null): string {
  if (!iso) return "Not yet synced";
  const date = new Date(iso);
  const diffMs = Date.now() - date.getTime();
  const diffMinutes = Math.round(diffMs / 60_000);
  if (diffMinutes < 1) return "just now";
  if (diffMinutes < 60) return `${diffMinutes} min ago`;
  const diffHours = Math.round(diffMinutes / 60);
  if (diffHours < 24) return `${diffHours} hr ago`;
  return formatDate(iso);
}

export function formatDate(iso: string): string {
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" });
}

export function daysUntil(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / (1000 * 60 * 60 * 24));
}

/** Title-cases a snake_case or kebab-case identifier, e.g. "BALANCE_ONLY" -> "Balance Only". */
export function titleCase(value: string): string {
  return value
    .toLowerCase()
    .split(/[_-]/)
    .map((w) => (w ? w[0].toUpperCase() + w.slice(1) : w))
    .join(" ");
}

export function accountTypeLabel(type: string): string {
  return titleCase(type);
}

export function institutionLabel(institutionId: string): string {
  return titleCase(institutionId);
}

/** Shared INR currency formatter used across dashboard widgets. */
export const formatCurrency = new Intl.NumberFormat("en-IN", {
  style: "currency",
  currency: "INR",
  maximumFractionDigits: 0,
});