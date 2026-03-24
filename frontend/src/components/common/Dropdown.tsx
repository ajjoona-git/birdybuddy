import { useEffect, useRef, useState } from 'react';
import type { DropdownMenu, Item } from '../../types/dropdown';
import ArrowDropDownIcon from '@mui/icons-material/ArrowDropDown';

const Dropdown = ({ items, onSelect, placeholder }: DropdownMenu) => {
  const [isOpen, setIsOpen] = useState(false);
  const [selectedLabel, setSelectedLabel] = useState<string | null>(null);
  const dropdownRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        dropdownRef.current &&
        !dropdownRef.current.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    };

    if (isOpen) {
      document.addEventListener('mousedown', handleClickOutside);
    }

    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  const handleSelect = (item: Item) => {
    onSelect(item);
    setSelectedLabel(item.label);
    setIsOpen(false);
  };

  return (
    <div ref={dropdownRef} className="relative inline-block">
      <button
        onClick={() => setIsOpen((prev) => !prev)}
        className={`w-20 border-b-2 pb-2 ${isOpen ? 'border-text-primary' : 'border-bg-secondary'}`}
      >
        {selectedLabel ?? placeholder} <ArrowDropDownIcon />
      </button>
      {isOpen && (
        <ul className="bg-bg-secondary border-border-secondary absolute z-10 w-full rounded-sm border">
          {items.map((item) => (
            <li
              key={item.id}
              onClick={() => handleSelect(item)}
              className="hover:bg-bg-tertiary cursor-pointer p-2 text-sm"
            >
              {item.label}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default Dropdown;
