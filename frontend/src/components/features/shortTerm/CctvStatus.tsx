import { Title } from '../../common/Title';
import { CctvStatusPanel } from './CctvStatusPanel';

export const CctvStatus = () => {
  return (
    <div className="flex flex-col gap-4 p-4">
      <Title title="CCTV 실황판" fontSize="text-2xl" />
      <CctvStatusPanel />
    </div>
  );
};
