// Consistent Asia/Kolkata date utilities (Sunday -> Saturday week convention)

export const KOLKATA_TZ = 'Asia/Kolkata';
export const WEEKDAYS_SHORT = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
export const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];

export function getTodayKolkata() {
  return new Date().toLocaleDateString('en-CA', { timeZone: KOLKATA_TZ });
}

export function getCurrentYearMonthKolkata() {
  const todayStr = getTodayKolkata();
  const [y, m, d] = todayStr.split('-').map(Number);
  return { year: y, month: m, day: d, dateStr: todayStr };
}

export function parseYmd(dateStr) {
  const [y, m, d] = String(dateStr).split('-').map(Number);
  return { year: y, month: m, day: d };
}

export function formatYmd(year, month, day) {
  return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
}

export function isLeapYear(year) {
  return (year % 4 === 0 && year % 100 !== 0) || year % 400 === 0;
}

export function getDaysInMonth(year, month) {
  // month is 1-indexed (1 = Jan, 2 = Feb, ...)
  if (month === 2) return isLeapYear(year) ? 29 : 28;
  return new Date(year, month, 0).getDate();
}

export function getFirstWeekdayOfMonth(year, month) {
  // Returns 0 (Sun) through 6 (Sat)
  return new Date(year, month - 1, 1).getDay();
}

export function shiftMonth(year, month, delta) {
  let m = month + delta;
  let y = year;
  while (m > 12) {
    m -= 12;
    y += 1;
  }
  while (m < 1) {
    m += 12;
    y -= 1;
  }
  return { year: y, month: m };
}

export function shiftDateYmd(dateStr, days) {
  const { year, month, day } = parseYmd(dateStr);
  const dt = new Date(Date.UTC(year, month - 1, day + days));
  return formatYmd(dt.getUTCFullYear(), dt.getUTCMonth() + 1, dt.getUTCDate());
}

export function formatDisplayDate(dateStr, options = { weekday: 'long', month: 'short', day: 'numeric', year: 'numeric' }) {
  if (!dateStr) return '';
  return new Date(`${dateStr}T00:00:00`).toLocaleDateString('en-US', options);
}

export function formatMonthYear(year, month) {
  return `${MONTH_NAMES[month - 1]} ${year}`;
}

export function isDateAfter(a, b) {
  return a > b; // Safe for YYYY-MM-DD strings
}
