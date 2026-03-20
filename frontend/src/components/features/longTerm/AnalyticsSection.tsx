import { Title } from "../../common/Title"
import { AnalyticsSectionGraph } from "./AnalyticsSectionGraph"

const data = [
  { label: "1월", count: 400 },
  { label: "2월", count: 300 },
  { label: "3월", count: 600 },
  { label: "4월", count: 800 },
  { label: "5월", count: 500 },
  { label: "6월", count: 400 },
  { label: "7월", count: 300 },
  { label: "8월", count: 600 },
  { label: "9월", count: 800 },
  { label: "10월", count: 500 },
  { label: "11월", count: 500 },
  { label: "12월", count: 500 },
];

export const AnalyticsSection = () => {
  return (
    <div className="flex flex-col w-full h-full min-h-0 min-w-0">
      <Title title="조류 데이터 추이" fontSize="text-xl" />
      {/* 부모 축소를 버티고 자식이 공간을 차지할 수 있도록 flex-1 min-h-0 min-w-0을 부여합니다. */}
      <div className="flex-1 w-full min-h-0 min-w-0 mt-2">
        <AnalyticsSectionGraph data={data} />
      </div>
    </div>
  )
}