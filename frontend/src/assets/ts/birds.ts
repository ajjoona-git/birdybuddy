export interface Bird {
  readonly id: number;
  readonly months: number[];
  readonly name: string;
  readonly size: string;
  readonly habitat: string;
  readonly food: string;
  readonly feature: string;
  readonly image: string;
}

export const MIGRATORY_BIRDS: Bird[] = [
  {
    id: 1,
    months: [3, 4, 5],
    name: '제비',
    size: '약 16~18cm',
    habitat: '인가, 농경지, 하천 주변',
    food: '날아다니는 곤충',
    feature: '꼬리깃이 길게 갈라져 있고, 날렵한 비행 능력을 갖춤',
    image: '/birds/1-swallow.webp',
  },
  {
    id: 2,
    months: [6, 7, 8],
    name: '백로',
    size: '약 50~100cm (종에 따라 상이)',
    habitat: '습지, 논, 하천',
    food: '물고기, 개구리, 수생곤충',
    feature: '전신이 눈부시게 하얀 깃털로 덮여 있으며 긴 다리가 특징',
    image: '/birds/2-egret.webp',
  },
  {
    id: 3,
    months: [9, 10, 11],
    name: '큰기러기',
    size: '약 70~90cm',
    habitat: '호수, 농경지, 갯벌',
    food: '곡물의 낟알, 풀뿌리',
    feature: '갈색 깃털과 주황색 부리가 특징이며 무리를 지어 비행함',
    image: '/birds/3-bigGoose.webp',
  },
  {
    id: 4,
    months: [12, 1, 2],
    name: '재두루미',
    size: '약 112~125cm',
    habitat: '평야, 습지, 갯벌',
    food: '식물의 뿌리, 곡물, 작은 어류',
    feature: '얼굴에 붉은색 피부가 드러나 있으며, 회색 몸통이 우아함',
    image: '/birds/4-crane.webp',
  },
  {
    id: 5,
    months: [3, 4, 5],
    name: '꾀꼬리',
    size: '약 26cm',
    habitat: '활엽수림, 정원, 공원',
    food: '곤충, 과일',
    feature: '온몸이 선명한 노란색이며 눈 주위에 검은 띠가 있음',
    image: '/birds/5-oriole.webp',
  },
  {
    id: 6,
    months: [6, 7, 8],
    name: '파랑새',
    size: '약 30cm',
    habitat: '숲, 마을 근처의 고목',
    food: '곤충(특히 비행 중 잡음)',
    feature: '이름처럼 전체적으로 푸른빛이 돌며, 부리와 다리가 붉음',
    image: '/birds/6-blueBird.webp',
  },
  {
    id: 7,
    months: [9, 10, 11],
    name: '도요새',
    size: '약 18~25cm (종별 상이)',
    habitat: '갯벌, 해안가',
    food: '갯지렁이, 작은 갑각류',
    feature: '매우 긴 부리를 가지고 있으며 갯벌을 콕콕 찍으며 이동함',
    image: '/birds/7-snipe.webp',
  },
  {
    id: 8,
    months: [12, 1, 2],
    name: '독수리',
    size: '약 100cm 이상 (날개폭 2.5m)',
    habitat: '평야, 하천 주변',
    food: '동물의 사체',
    feature: '갈색 깃털과 크고 굽은 부리, 머리 부분에 깃털이 거의 없음',
    image: '/birds/8-eagle.webp',
  },
];
