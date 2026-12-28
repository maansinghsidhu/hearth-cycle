# HearthCycle (Italian)

**Programma di manutenzione domestica stagionale, timer di durata per HVAC e anodi, e registro seriali degli elettrodomestici — progettato offline-first per i proprietari di casa.**

## Caratteristiche Principali
- **Quadrante di cura stagionale e almanacco per zone:** tieni traccia della manutenzione di primavera, estate, autunno e inverno tra HVAC e aria, idraulica e acqua, tetto ed esterni, elettricità e sicurezza.
- **Notifiche di manutenzione interattive:** i promemoria includono specifiche esatte di filtri e consumabili (es. `16x25x1 MERV 11`) con i pulsanti **Segna come fatto** e **Posticipa 7g** direttamente nella schermata di notifica.
- **Indicatori di vita utile residua (RUL):** monitora l'età dell'apparecchio e l'anno stimato di sostituzione per caldaia, anodo dello scaldabagno, tetto architettonico e pompa di sollevamento.
- **Registro specifiche apparecchi e portabilità CSV/JSON:** memorizza numeri di modello, numeri di serie, note di garanzia ed esporta backup portatili in CSV o JSON in qualsiasi momento senza vincoli di blocco.
- **Widget Home Screen Jetpack Glance:** visualizza le tue prossime 3 faccende domestiche direttamente sulla schermata iniziale di Android.
- **HearthCycle Pro (Facoltativo):** sblocca lo scanner per targhette CameraX con Gemini 2.5 Flash, la sincronizzazione cloud multi-immobile e familiare, dossier di servizio PDF professionali per acquirenti e rivendita, e previsioni CapEx a 10 anni.

## Garanzia sulla Privacy
- Il monitoraggio della manutenzione principale, gli indicatori di durata, i promemoria e i backup CSV/JSON funzionano **al 100% offline**, senza pubblicità e senza alcuna registrazione obbligatoria.
- L'accesso Google opzionale e la sincronizzazione Cloud Firebase sono rigorosamente facoltativi nelle Impostazioni.

## Compilazione dal Sorgente
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Licenza
Licenza Apache 2.0 — Northfield Software LTD (`maanindersinghsidhu@gmail.com`).
