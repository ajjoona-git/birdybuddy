import type { Bird } from "../../assets/ts/birds"

interface BirdProps {
  bird: Bird;
}

export const Card = ({bird}: BirdProps) =>{
  return(

    <div className="w-full pb-4 flex flex-1 flex-col gap-2">
      <div>
        <img src={bird.image} alt={bird.name} className="aspect-video"/>
      </div>
      <div>
        <div className="text-text-secondary"><strong>종명: {bird.name}</strong></div>
        <div className="text-text-tertiary"><strong>몸길이: </strong>{bird.size}</div>
        <div className="text-text-tertiary"><strong>도래시기: </strong>{bird.months.join(", ")}월</div>
        <div className="text-text-tertiary"><strong>먹이: </strong>{bird.food}</div>
        <div className="text-text-tertiary"><strong>서식지: </strong>{bird.habitat}</div>
        <div className="text-text-tertiary"><strong>특징</strong></div>
        <div className="text-text-tertiary">: {bird.feature}</div>
      </div>
  </div>
  )
}