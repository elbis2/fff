# ClutchKit (Minecraft 1.21.11 - Fabric)

Sadece istemci (client) modu. Sunucuya mod kurmana gerek yok.

## Jar dosyasini nasil alirim (GitHub ile)
1. GitHub'da yeni bir repo ac.
2. Bu klasorun ICINDEKI her seyi repoya yukle (`.github`, `gradle`, `src` klasorleri ve `gradlew`, `build.gradle` vb. dosyalar dahil).
3. Repoda **Actions** sekmesine gir. "build" calismasi bitince (yesil tik) ustune tikla.
4. Sayfanin altindaki **Artifacts** bolumunden indir, zipten cikar.
5. Icindeki **clutchkit-1.0.0.jar** dosyasini kullan (`-sources` yazan dosyayi degil).

## Kurulum
`.minecraft/mods` klasorune sunlari koy:
- `clutchkit-1.0.0.jar`
- Fabric API (1.21.11 surumu)

## Tuslar (Ayarlar > Kontroller > ClutchKit'ten degistirilebilir)
| Tus | Ne yapar |
|-----|----------|
| H | Blok ipuclari ac/kapat (varsayilan ACIK) |
| Y | Otomatik kule ac/kapat (varsayilan KAPALI) |
| U | Mini arka pencere ac/kapat (varsayilan ACIK) |
| O | Otomatik W-tap ac/kapat (varsayilan KAPALI) |
| I | Hedef paneli ac/kapat (varsayilan ACIK) |
| P | Rahat gorsel + FPS ayarini uygula (oyun acilirken de bir kere otomatik uygulanir) |

## Ozellikler
- Yesil kutu: elindeki blok tam nereye koyulacak. Kirmizi: kendi icine koyamazsin.
- Sari kutu: havadayken ayaginin altina koyulacak kule / kurtarma noktasi.
- Acik mavi ince zemin + "Duvar: N blok" yazisi: baktigin duvarin tepesi ve kac blok cikman gerektigi.
- Otomatik kule (Y): blok elindeyken ziplarsan blogu senin yerine zamaninda koyar. Sadece yukari ziplarken calisir.
- Mini arka pencere: ekranin ustunde kucuk kutu. Arkandaki oyuncular kirmizi, canavarlar turuncu nokta. 6 blok icinde oyuncu varsa cerceve kirmizi yanar.
- Hedef paneli: sol ustte baktigin / son vurdugun varligin cani ve zirhi.
- Rahat ayar (P): kamera sallanmasi, hasar egilmesi, FOV oynamalari kapanir; golgeler kapanir; V-Sync kapanir ve FPS limiti kalkar.

Not: Hile sayilan seyler (otomatik kule, otomatik W-tap) varsayilan KAPALI. Sunucunun kurallarina gore ac.
