interface Cctv {
      cctvId: number;
      mapX: number;
      mapY: number;
      headingDeg: number;
      fovDeg: number;
      ingestCount: number;
      totalCount: number;
}

const CCTV_LIST: Cctv[]= [
   {
      "cctvId": 1,
      "mapX": 0.15,
      "mapY": 0.70,
      "headingDeg": 0,
      "fovDeg": 90,
      "ingestCount": 5,
      "totalCount": 45
    },
    {
      "cctvId": 2,
      "mapX": 0.34,
      "mapY": 0.43,
      "headingDeg": 90,
      "fovDeg": 90,
      "ingestCount": 12,
      "totalCount": 45
    },
    {
      "cctvId": 3,
      "mapX": 0.50,
      "mapY": 0.40,
      "headingDeg": 180,
      "fovDeg": 90,
      "ingestCount": 8,
      "totalCount": 45
    },
    {
      "cctvId": 4,
      "mapX": 0.35,
      "mapY": 0.60,
      "headingDeg": 270,
      "fovDeg": 90,
      "ingestCount": 15,
      "totalCount": 45
    }
]

export const CctvStatusPanel = () => {
  return (
    <div className="p-2 bg-emerald-500">
      <div className="relative">
        <img src="/maps/cctvMap.png" className="aspect-5/4" alt="CCTV-MAP"/>

        {/* {CctvList.map((cctv) => (
          <div
            key={cctv.cctvId}
            style={{
              left: `${cctv.mapX * 100}%`,
              top: `${cctv.mapY * 100}%`,
            }}
            className="absolute  size-5 bg-red-500 rounded-full -translate-x-1/2 -translate-y-1/2 flex justify-center text-white text-sm"
          >
            {cctv.cctvId}
          </div>
        ))} */}
      </div>
    </div>
  )
}
