import { MIGRATORY_BIRDS } from "../../../assets/ts/birds";
import { Card } from "../../common/Card";
import { Title } from "../../common/Title";

interface MonthProps {
  month: number;
}

export const BirdInfoSection = ({month}: MonthProps) => {
  const filtered = MIGRATORY_BIRDS.filter((bird) => bird.months.includes(month));

  return(
    <div className="p-2 gap-4 flex flex-col h-full overflow-hidden">
    <Title title={`${month}월 조류정보`} fontSize="text-xl" />
    <div className="flex flex-col flex-1 overflow-auto">
    {filtered.map((bird) => (
      <Card key={bird.id} bird={bird}></Card>
    ))}
    </div>
    </div>
  )
}