# Politique de Confidentialité — GrainSpec

**Date d’entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** support@northfieldsoftware.co.uk  
**URL de la politique publique :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec

## 1. Données Locales Hors-Ligne
GrainSpec fonctionne hors-ligne par défaut sans nécessiter de compte ni de connexion. Vos registres de lots de bois, lectures d’humidité et préférences sont stockés localement sur votre appareil via Android Room et Jetpack DataStore.

## 2. Inspection par Caméra et Photos
L’autorisation de la caméra (`android.permission.CAMERA`) est utilisée exclusivement dans l’écran de la Loupe Macro 10x pour la visualisation du bois de bout en direct. Les images sélectionnées ou partagées via Share Target restent sur votre appareil sauf si vous lancez explicitement une inspection Pro par IA Gemini.

## 3. Synchronisation Cloud et IA (GrainSpec Pro)
- **Gemini 2.5 Flash (Firebase AI Logic) :** Lorsque vous appuyez sur **Inspecter le Bois de Bout** en tant qu’utilisateur Pro actif, l’image sélectionnée et le prompt macroscopique sont transmis de manière sécurisée à Google Firebase AI Logic pour l’analyse.
- **Google Sign-In et Cloud Firestore :** La sauvegarde d’atelier optionnelle utilise Google Credential Manager et Firebase Auth (`grain-spec-6x5bc`) pour synchroniser uniquement vos lots enregistrés dans notre base de données dédiée (`grain-spec`). Vous pouvez vous déconnecter ou supprimer vos données locales à tout moment.

## 4. Facturation et Publicités
GrainSpec contient **zéro SDK publicitaire tiers**. Les abonnements et achats à vie sont gérés exclusivement par Google Play Billing.

## 5. Suppression des Données et Contact
Pour demander la suppression des données de sauvegarde cloud, envoyez un e-mail à `support@northfieldsoftware.co.uk` avec l’e-mail de votre compte ou déconnectez-vous et supprimez les lots synchronisés dans les Paramètres.