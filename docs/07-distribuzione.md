# Distribuzione

*Aggiornato al 9 dicembre 2026. Requisiti degli store da ricontrollare prima di ogni pubblicazione.*

Z-Machine Rebirth si distribuisce **gratis**: l'APK Android sul Google Play Store e la versione PC su itch.io. Nessuna pubblicità, nessun acquisto in-app.

## 1. Canali

| Canale | Piattaforma | Costo | Note |
| --- | --- | --- | --- |
| Google Play Store | Android | 25 dollari, una tantum, per l'account sviluppatore | Unica spesa prevista oltre all'abbonamento attuale, da confermare |
| itch.io | Windows, macOS, Linux | Gratuito | Il prezzo si può impostare a zero, con offerta libera facoltativa |
| GitHub Releases | Android (APK) e PC | Gratuito | Copia di ogni versione, accanto al sorgente |
| F-Droid (facoltativo) | Android | Gratuito | Store dedicato al software libero; compila dal sorgente, quindi richiede solo dipendenze open source |

## 2. Google Play Store

- **Account sviluppatore personale**: quota una tantum di 25 dollari, verifica dell'identità e verifica di un dispositivo Android ([fonte](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en-GB)).
- **Test obbligatorio prima della pubblicazione**: gli account personali nuovi devono completare un periodo di test chiuso con un gruppo di tester prima di andare in produzione. Numero di tester e durata vanno verificati al momento dell'iscrizione.
- **targetSdk**: dal 31 agosto 2026 nuove app e aggiornamenti devono avere come target Android 16 (API 36) o superiore ([fonte](https://developer.android.com/google/play/requirements/target-sdk)).
- **minSdk**: è indipendente dal targetSdk e resta il più basso possibile, come stabilito in [Architettura](02-architettura.md). Il target alto e il minimo basso convivono: si usano solo le API disponibili sul minimo, con controlli di versione dove serve.
- **Scheda dello store**: il nome dell'app non contiene "Zork". Nella descrizione si può scrivere in modo descrittivo "compatibile con i file di Zork I-III", spiegando che i file di gioco non sono inclusi.
- **Contenuti**: l'app non scarica e non linka i file di gioco, coerentemente con [Licenze e marchi](05-licenze-e-marchi.md).

## 3. itch.io

- Pagina gratuita con build per Windows, macOS e Linux.
- La versione PC si impacchetta con il runtime Java incluso, così l'utente non deve installare nulla: zip portabile fatto con `jpackage` (vedi [Versione per PC](36-versione-pc.md)).
- Stesse regole su nome e file di gioco del Play Store.

## 4. GPLv3 e store

- Pubblicare su Play Store e itch.io un'app GPLv3 è consentito.
- Ogni versione pubblicata deve avere il **sorgente corrispondente disponibile**: basta un tag su GitHub per ogni release e un link al repository nella scheda e nella schermata "Informazioni" dell'app.
- La schermata "Informazioni" elenca anche i crediti degli asset e le licenze delle librerie usate.

## 5. Firma delle app

- La chiave di firma Android è personale e non va mai nel repository.
- Si conserva in un luogo sicuro con un backup: perderla impedisce di aggiornare l'app sul Play Store se non si usa la firma gestita da Google.
