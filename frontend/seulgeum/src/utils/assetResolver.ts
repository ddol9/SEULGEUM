/**
 * assetResolver.ts
 * 에셋 키를 실제 파일 경로(URL)로 변환하는 유틸리티.
 *
 * 폴더 구조:
 *   public/assets/
 *     backgrounds/
 *       {key}/              ← backgroundKey
 *         {subKey}.png|jpg  ← backgroundSubKey (없으면 default.png)
 *     characters/
 *       {key}/              ← characterKey
 *         {emotion}.png     ← emotion (없으면 default.png)
 */

/** .jpg로 저장된 배경 에셋 키 목록 (나머지는 .png) */
const JPG_BG_SET = new Set<string>([
  'concert/concert_poster',
  'concert/concert_hall',
  'department_store/default',
  'department_store/clothing_closeup',
  'department_store/shoes_closeup',
  'department_store/bag_closeup',
  'department_store/jewelry_closeup',
  'department_store/female_outfit_400k_closeup',
  'department_store/male_outfit_400k_closeup',
  'department_store/female_outfit_150k_closeup',
  'department_store/male_outfit_150k_closeup',
  'room/wedding_invitation_closeup',
  'wedding/default',
  'living_room/carnation',
]);

export function getBgUrl(key: string, subKey?: string | null): string {
  const sub = subKey ?? 'default';
  const assetKey = `${key}/${sub}`;
  const ext = JPG_BG_SET.has(assetKey) ? 'jpg' : 'png';
  return `/assets/backgrounds/${assetKey}.${ext}`;
}

export function getCharUrl(key: string | null | undefined, emotion?: string | null): string {
  if (!key) return '';
  const emo = emotion ?? 'default';
  return `/assets/characters/${key}/${emo}.png`;
}
