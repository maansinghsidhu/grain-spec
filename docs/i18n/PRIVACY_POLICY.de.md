# Datenschutzrichtlinie — GrainSpec

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Anschrift:** 89 Queens Head Road, Birmingham, Großbritannien  
**Kontakt:** support@northfieldsoftware.co.uk  
**Öffentliche Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec

## 1. Lokale Offline-Daten
GrainSpec funktioniert standardmäßig offline, ohne ein Konto oder eine Anmeldung zu erfordern. Ihre Holzstapeldatensätze, Feuchtigkeitsmessungen und Einstellungen werden lokal auf Ihrem Gerät über Android Room und Jetpack DataStore gespeichert.

## 2. Kamera- & Fotoinspektion
Die Kameraberechtigung (`android.permission.CAMERA`) wird ausschließlich im 10x Makro-Lupen-Bildschirm für die Live-Stirnholzbetrachtung verwendet. Ausgewählte oder geteilte Fotos verbleiben auf Ihrem Gerät, es sei denn, Sie starten explizit eine Pro-Fotoinspektion mit Gemini KI.

## 3. Cloud-Synchronisation & KI (GrainSpec Pro)
- **Gemini 2.5 Flash (Firebase AI Logic):** Wenn Sie als aktiver Pro-Nutzer auf **Stirnholz untersuchen** tippen, werden das ausgewählte Bild und der makroskopische Prompt sicher an Google Firebase AI Logic übertragen, um die Holzart und Fehler zu analysieren.
- **Google Sign-In & Cloud Firestore:** Das optionale Werkstatt-Backup verwendet den Google Credential Manager und isoliertes Firebase Auth (`grain-spec-6x5bc`), um nur Ihre gespeicherten Stapel in unserer dedizierten Datenbank (`grain-spec`) zu synchronisieren. Sie können sich jederzeit abmelden oder lokale Daten löschen.

## 4. Abrechnung & Werbung
GrainSpec enthält **keinerlei Werbung von Drittanbietern**. In-App-Abonnements und Käufe werden ausschließlich über Google Play Billing abgewickelt.

## 5. Datenlöschung & Kontakt
Um die Löschung von Cloud-Backup-Datensätzen zu beantragen, senden Sie eine E-Mail an `support@northfieldsoftware.co.uk` mit Ihrer Kontonummer oder melden Sie sich ab und entfernen Sie synchronisierte Datensätze in den Einstellungen.