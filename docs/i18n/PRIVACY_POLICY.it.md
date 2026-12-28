# Informativa sulla Privacy — GrainSpec

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito  
**Contatto:** support@northfieldsoftware.co.uk  
**URL della politica pubblica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec

## 1. Dati Locali Offline
GrainSpec funziona offline per impostazione predefinita senza richiedere account o accessi. I record dei lotti di legname, le letture di umidità e le preferenze sono memorizzati localmente sul dispositivo tramite Android Room e Jetpack DataStore.

## 2. Ispezione con Fotocamera e Foto
L’autorizzazione della fotocamera (`android.permission.CAMERA`) viene utilizzata esclusivamente nella schermata della Lente Macro 10x per la visualizzazione del legno di testa in tempo reale. Le immagini selezionate o condivise tramite Share Target rimangono sul dispositivo a meno che non si avvii esplicitamente un’ispezione Pro con IA Gemini.

## 3. Sincronizzazione Cloud e IA (GrainSpec Pro)
- **Gemini 2.5 Flash (Firebase AI Logic):** Quando tocchi **Ispeziona Legno di Testa** come utente Pro attivo, l’immagine selezionata e il prompt macroscopico vengono trasmessi in sicurezza a Google Firebase AI Logic per restituire l’analisi di specie e difetti.
- **Google Sign-In e Cloud Firestore:** Il backup opzionale di falegnameria utilizza Google Credential Manager e Firebase Auth isolato (`grain-spec-6x5bc`) per sincronizzare solo i lotti salvati nel nostro database dedicato (`grain-spec`). Puoi uscire o eliminare i dati locali in qualsiasi momento.

## 4. Fatturazione e Annunci
GrainSpec contiene **zero SDK pubblicitari di terze parti**. Gli abbonamenti e gli acquisti una tantum sono gestiti rigorosamente da Google Play Billing.

## 5. Cancellazione dei Dati e Contatto
Per richiedere la cancellazione dei dati di backup cloud, invia un’e-mail a `support@northfieldsoftware.co.uk` con l’e-mail del tuo account o esci e rimuovi i record sincronizzati nelle Impostazioni.