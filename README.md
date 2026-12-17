# byeblack (Fabric 1.21.11)

Iki yeni boyut + 4 yaratik.

## Boyutlar
- `byeblack:void`  — her yer siyah, End benzeri. **Void Stalker** (3 blok boyunda, insansı) burada dolaşır.
  Simple Voice Chat kuruluysa mikrofonla konuştuğunda sesini duyar ve olduğun yere yürür (64 blok menzil, son 3 sn).
- `byeblack:corridor` — koridor + 3 renkli kapı (ladin/crimson/warped). Her kapı ayrı labirente ışınlar:
  1. Yosunlu Labirent → Pale Walker
  2. Kanlı Labirent → Crawler
  3. Kemik Labirenti → Hollow Giant
  Labirentin doğu köşesindeki meşe kapı seni koridora geri atar. Koridorun sonundaki demir kapı dünyana geri gönderir.

## Nasil girilir (komutsuz)
- **Koridor:** Overworld'de dunyanin (0,0) cevresinde yapilar olusur. Kuzeydoguda (~30,-30) koyu deepslate ev var; icindeki kirmizi (crimson) kapi Koridor'a goturur.
  Diger yapilar: harap gozcu kulesi (-30,24), siyah tas halkasi (-24,-20), terk edilmis kulube (20,30).
- **Void:** End'in ana adasinin ALTINDA, boslukta kapali gizli bir oda var (x20..30, y29..35, z-22..-12). Duvari kirip icine gir, kara-mese kapi Void'e acilir.
  (Oda, bir oyuncu End'e ilk girdiginde kurulur.)

## Komutlar (herkes kullanabilir)
- `/byeblack void`
- `/byeblack corridor`
- `/byeblack home`

## Derleme
GitHub'a yükle -> Actions sekmesi -> "build" -> Artifacts'tan jar'ı indir.
Ya da bilgisayarda: `gradle build` (Gradle 9.2+, JDK 21) -> `build/libs/byeblack-1.0.0.jar`.

## Aternos
mods klasörüne: bu jar + Fabric API + (sesli özellik için) Simple Voice Chat.
