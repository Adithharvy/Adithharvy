import test from 'node:test';
import assert from 'node:assert/strict';
import { addDays, calendarCells, formatDate, monthRange, validDateParts } from '../src/dates.js';

test('dashboard window crosses into January without dropping dates', () => {
  assert.equal(addDays('2026-12-28', 30), '2027-01-27');
  assert.equal(addDays('2026-12-31', 1), '2027-01-01');
});
test('month ranges cover leap February and the century exception', () => {
  assert.deepEqual(monthRange(2028, 1), { from: '2028-02-01', to: '2028-02-29' });
  assert.equal(monthRange(2100, 1).to, '2100-02-28');
});
test('calendar is Monday-first and has space for all 31 days', () => {
  const cells = calendarCells(2026, 2);
  assert.equal(cells.length, 42); assert.equal(cells[6], 1); assert.equal(cells[36], 31);
});
test('form accepts an unknown leap year but rejects impossible known dates', () => {
  assert.equal(validDateParts(2, 29, ''), true);
  assert.equal(validDateParts(2, 29, 2000), true);
  assert.equal(validDateParts(2, 29, 2001), false);
  assert.equal(validDateParts(4, 31, ''), false);
  assert.equal(validDateParts(13, 1, ''), false);
  assert.equal(validDateParts(1, 1, -1), false);
});
test('date labels preserve date-only inputs', () => {
  assert.equal(formatDate('2027-01-02', { month: 'short', day: 'numeric' }), '2 Jan');
});
