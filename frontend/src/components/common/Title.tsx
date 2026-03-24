import type { DropdownMenu } from '../../types/dropdown';
import Dropdown from './Dropdown';

interface TitleProps {
  title: string;
  fontSize?: Allowed;
  dropdowns?: DropdownMenu[];
}

type Allowed = 'text-sm' | 'text-md' | 'text-lg' | 'text-xl' | 'text-2xl';

export const Title = ({
  title,
  fontSize = 'text-xl',
  dropdowns,
}: TitleProps) => {
  return (
    <div
      className={`border-border-primary text-text-secondary flex w-full justify-between border-b font-bold ${fontSize}`}
    >
      <div className="pb-2">{title}</div>
      <div className="flex flex-row">
        {dropdowns?.map((dropdown, index) => (
          <Dropdown
            key={index}
            items={dropdown.items}
            onSelect={dropdown.onSelect}
            placeholder={dropdown.placeholder}
          />
        ))}
      </div>
    </div>
  );
};
