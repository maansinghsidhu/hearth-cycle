# HearthCycle

**Saisonaler Wartungsplan, Lebensdauer-Timer für Heizung und Anoden sowie Geräteserie-Ordner — offline entwickelt für Hausbesitzer.**

## Hauptfunktionen
- **Saisonales Pflege-Rad & Systemzonen-Almanach:** Verfolgen Sie Frühlings-, Sommer-, Herbst- und Winterwartungen in den Bereichen Klima & Luft, Sanitär & Wasser, Dach & Außenbereich sowie Elektrik & Sicherheit.
- **Interaktive Wartungserinnerungen:** Erinnerungen enthalten genaue Filter- und Verbrauchsmaterialspezifikationen (z. B. `16x25x1 MERV 11`) mit den Tasten **Erledigt** und **7T pausieren** direkt in der Benachrichtigungsleiste.
- **Restlebensdauer-Anzeigen (RUL):** Überwachen Sie das Gerätealter und das geschätzte Austauschjahr für Ihre Heizung, die Warmwasser-Opferanode, das architektonische Dach und die Pumpe.
- **Geräteordner & CSV/JSON-Portabilität:** Speichern Sie Modellnummern, Seriennummern, Garantienotizen und exportieren Sie jederzeit tragbare CSV- oder JSON-Backups ganz ohne Herstellerbindung.
- **Jetpack Glance Startseiten-Widget:** Sehen Sie Ihre nächsten 3 Hausarbeiten direkt auf Ihrem Android-Startbildschirm.
- **HearthCycle Pro (Optional):** Schalten Sie den Gemini 2.5 Flash KameraX Typenschild-OCR-Scanner, die haushaltsweite Cloud-Synchronisierung, professionelle PDF-Hauswartungsdossiers für Käufer und 10-Jahres-CapEx-Prognosen frei.

## Datenschutzgarantie
- Die Kernwartung, Lebensdauer-Anzeigen, Erinnerungen und CSV/JSON-Exporte funktionieren **100 % offline** ohne Werbung und ohne obligatorische Registrierung.
- Die optionale Google-Anmeldung und Firebase Cloud-Synchronisierung sind in den Einstellungen streng optional.

## Aus dem Quellcode erstellen
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Lizenz
Apache License 2.0 — Northfield Software LTD (`maanindersinghsidhu@gmail.com`).
