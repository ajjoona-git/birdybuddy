import type { Bird } from "../../assets/ts/birds"

interface BirdProps {
  bird: Bird;
}

export const Card = ({bird}: BirdProps) =>{
  return(

    <div className="w-full pb-4 flex flex-col gap-2">
      <div>
        <img src={bird.image} alt={bird.name} className="aspect-video"/>
      </div>
      <div>
        <div><strong>종명: </strong>{bird.name}</div>
        <div><strong>몸길이: </strong>{bird.size}</div>
        <div><strong>도래시기: </strong>{bird.months.join(", ")}월</div>
        <div><strong>먹이: </strong>{bird.food}</div>
        <div><strong>서식지: </strong>{bird.habitat}</div>
        <div><strong>특징</strong></div>
        <div>: {bird.feature}</div>
      </div>
  </div>
  )
}