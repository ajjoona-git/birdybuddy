export interface Item {
  id: string;
  label: string;
}

export interface DropdownMenu {
  items: Item[];
  onSelect: (item: Item) => void;
  placeholder?: string;
}

export const Altitudes = [
  { id: '1000', label: '1000' },
  { id: '3000', label: '3000' },
  { id: '5000', label: '5000' },
];

export const Periods = [
  { id: 'year', label: '연간' },
  { id: 'month', label: '월간' },
  { id: 'day', label: '일간' },
];
