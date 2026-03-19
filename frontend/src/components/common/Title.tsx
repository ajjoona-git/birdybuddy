interface TitleProps {
  title: string;
  fontSize?: Allowed;
}

type Allowed = 'text-sm' | 'text-md' | 'text-lg' | 'text-xl' | 'text-2xl';

export const Title = ({ title, fontSize = "text-xl" }: TitleProps) => {
  return (
    <div className={`w-full flex border-b border-border-primary pb-2 font-bold text-text-secondary ${fontSize}`}>
      {title}
    </div>
  );
};
