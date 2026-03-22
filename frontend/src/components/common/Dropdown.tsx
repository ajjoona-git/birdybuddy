import { useEffect, useRef, useState } from 'react';
import type { DropdownMenu, Item } from '../../types/dropdown';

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
      <button onClick={() => setIsOpen((prev) => !prev)} className="border p-2">
        {selectedLabel ?? placeholder}
      </button>
      {isOpen && (
        <ul className="absolute z-10 w-full border bg-white">
          {items.map((item) => (
            <li
              key={item.id}
              onClick={() => handleSelect(item)}
              className="cursor-pointer p-2 hover:bg-gray-100"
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
