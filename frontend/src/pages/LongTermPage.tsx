const LongTermPage = () => {
  return (
    <div className="grid lg:grid-cols-3 grid-cols-1 gap-4 h-full w-full p-4 bg-fuchsia-600">
      <div className="lg:col-span-2 grid md:grid-cols-2 grid-cols-1 gap-4 bg-cyan-200">
        <div className="md:col-span-2 p-4 bg-cyan-300">
          그래프 영역
        </div>

        <div className="p-4 bg-cyan-300">
          레이더 영역
        </div>
        <div className="p-4 bg-cyan-300">
          cctv 보고서 영역
        </div>
      </div>

    {/* 분리 필요 */}
      <div className="lg:col-span-1 p-4 bg-cyan-200">
        조류 정보 카드
      </div>

    </div>
  )
}

export default LongTermPage;