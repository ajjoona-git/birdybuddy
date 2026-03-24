export interface Item {
  id: string;
  label: string;
}

export interface DropdownMenu {
  items: Item[];
  onSelect: (item: Item) => void;
  placeholder?: string;
}
