# Icona dell'app

*Scritta il 10 dicembre 2026. L'immagine è del maintainer: una lanterna con la Z su un quadrato scuro arrotondato.*

## Da dove viene

- Originale: `app/icon-source/zmachine.jpeg`, 1024×1024, con un margine bianco intorno al quadrato scuro (da 101 a 922 pixel, angoli con raggio di circa 167).
- I file di Android si ricavano da qui. Per cambiare l'icona si sostituisce l'originale e si rigenerano i PNG.

## I file per Android

| File | Per chi | Cosa contiene |
| --- | --- | --- |
| `mipmap-*/ic_launcher.png` (48 dp) | Android 6 e 7 (minSdk 23) | Il quadrato scuro ritagliato, angoli trasparenti |
| `mipmap-anydpi-v26/ic_launcher.xml` | Android 8 e successivi | Icona adattiva: sfondo e primo piano |
| `values/ic_launcher_background.xml` | Icona adattiva | Lo sfondo, `#1F2732`, il colore dei bordi del quadrato |
| `mipmap-*/ic_launcher_foreground.png` (108 dp) | Icona adattiva | Il quadrato senza margine bianco, rimpicciolito perché la lanterna stia nella zona sicura di 66 dp: ogni launcher la taglia nella sua forma (cerchio, goccia, quadrato) |

`android:icon` e `android:roundIcon` nel manifest puntano entrambi a `@mipmap/ic_launcher`. L'APK di debug pesa circa 12,2 MB.
