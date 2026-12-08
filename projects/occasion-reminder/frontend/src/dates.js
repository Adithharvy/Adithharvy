export const MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
export function parseDate(value) {
  const [year, month, day] = value.split('-').map(Number);
  return new Date(year, month - 1, day, 12); // local noon avoids UTC conversion shifting the date
}
export function isoDate(date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
}
export function addDays(value, days) {
  const date = parseDate(value); date.setDate(date.getDate() + days); return isoDate(date);
}
export function monthRange(year, month) {
  return { from: isoDate(new Date(year, month, 1, 12)), to: isoDate(new Date(year, month + 1, 0, 12)) };
}
export function calendarCells(year, month) {
  const offset = (new Date(year, month, 1).getDay() + 6) % 7;
  const count = new Date(year, month + 1, 0).getDate();
  return Array.from({ length: Math.ceil((offset + count) / 7) * 7 }, (_, i) => i >= offset && i < offset + count ? i - offset + 1 : null);
}
export function formatDate(value, options = { month: 'short', day: 'numeric' }) {
  return new Intl.DateTimeFormat('en-GB', options).format(parseDate(value));
}
export function validDateParts(month, day, year) {
  const y = year === '' || year === null ? 2000 : Number(year);
  const m = Number(month), d = Number(day);
  if (!Number.isInteger(y) || y < 1 || y > 9998 || !Number.isInteger(m) || m < 1 || m > 12 || !Number.isInteger(d) || d < 1) return false;
  // Date.UTC interprets years 0–99 specially, so set the full year explicitly.
  const date = new Date(0); date.setUTCFullYear(y, m - 1, d);
  return date.getUTCFullYear() === y && date.getUTCMonth() === m - 1 && date.getUTCDate() === d;
}
