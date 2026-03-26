/**
 * assetResolver.ts
 * 에셋 키를 실제 파일 경로(URL)로 변환하는 유틸리티.
 *
 * 폴더 구조:
 *   public/assets/
 *     backgrounds/
 *       {key}/              ← backgroundKey
 *         {subKey}.png      ← backgroundSubKey (없으면 default.png)
 *     characters/
 *       {key}/              ← characterKey
 *         {emotion}.png     ← emotion (없으면 default.png)
 *
 * 예시:
 *   getBgUrl('room', 'before_drop_coffee') → '/assets/backgrounds/room/before_drop_coffee.png'
 *   getBgUrl('home_morning')               → '/assets/backgrounds/home_morning/default.png'
 *   getCharUrl('mom', 'happy')             → '/assets/characters/mom/happy.png'
 *   getCharUrl('me_default', 'neutral')    → '/assets/characters/me_default/neutral.png'
 *   getCharUrl(null)                       → '' (캐릭터 없음)
 */

export function getBgUrl(key: string, subKey?: string | null): string {
  const sub = subKey ?? 'default';
  return `/assets/backgrounds/${key}/${sub}.png`;
}

export function getCharUrl(key: string | null | undefined, emotion?: string | null): string {
  if (!key) return '';
  const emo = emotion ?? 'default';
  return `/assets/characters/${key}/${emo}.png`;
}
