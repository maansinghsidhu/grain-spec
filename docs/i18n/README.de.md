# GrainSpec — Holzbestimmung, EMC-Bewegung & Fehler-Werkbank

**GrainSpec** (`com.northfield.grainspec`) ist ein 100% offline nutzbares Holzanatomie-Xylarium, eine 10x Makro-Kameralupe, ein saisonaler Schwindungssimulator nach Holzausgleichsfeuchte (EMC%) und ein Holzfehler-Triage-Notizbuch für Tischler, Holzbildhauer und Zimmerleute.

## Hauptfunktionen
- **10x Makro-Lupe mit Taschenlampe & Android Share Target:** Kalibriertes Fadenkreuz mit Millimeterskala, 1x–10x digitaler Vergrößerung und Android-Teilziel.
- **Offline-Xylarium mit 85+ Arten:** Filtern Sie Laubhölzer und Nadelhölzer nach Porenanordnung, Markstrahlen, Thyllen, Herkunft, Janka-Härte, Rohdichte und Staubsensibilisierungs-Warnungen.
- **Interaktiver Poren- & Schwindungssimulator:** Passen Sie EMC- und Brettbreitenregler an, um tangentiale, radiale und Riftschnitt-Ausdehnung in Millimetern oder Zoll zu berechnen.
- **Fehlertriage & Holzstapel-Protokoll:** Diagnostizieren Sie Risse, Waldkante, Insektenfraß und protokollieren Sie Stapel mit sicherem CSV- oder JSON-Export.
- **GrainSpec Pro (Optional):** Schaltet Gemini 2.5 Flash KI-Fotoerkennung, kundenfertige Holzspezifikations-PDFs und Cloud-Backup via Google Sign-In & Cloud Firestore frei.

## Datenschutz- & Offline-Garantie
- Keine Werbung und kein Zwang zur Registrierung.
- Xylarium, EMC-Rechner, Fehleratlas und Stapelprotokoll arbeiten zu 100% offline.

## Aus dem Quellcode bauen
```bash
./gradlew assembleDebug testDebugUnitTest
```