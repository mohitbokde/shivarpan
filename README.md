# शिवार्पण 🔱
**ज्ञान • भक्ति • दर्शन**

निर्माता: **मोहित बोकडे**

Divine Premium Blue थीम वाला हिंदी भक्ति ऐप (Kotlin + Jetpack Compose + Firebase)।

## ऐप में क्या है
- सुरक्षित प्रवेश: सिर्फ़ पासवर्ड (ईमेल या निजी जानकारी नहीं)। Admin, User 1, User 2
- आराध्य चुनना और बदलना; उसी के अनुसार रोज़ की कथा, श्लोक, दर्शन
- Home: तारीख, राशिफल, राहु काल, सूर्योदय/सूर्यास्त, पर्व, ज्ञान, Quiz
- राशिफल (12 राशियाँ), देवता-संग्रह (रुद्रावतार, विष्णु अवतार, भैरव, महाविद्या, दुर्गा रूप)
- दर्शन (मंदिर + ऐप के अंदर YouTube वीडियो), भजन (श्रेणी + YouTube खोज)
- किताबें (Firebase Storage से, Admin जोड़/बदल/हटा सकता है)
- Quiz, Calendar/History (हर यूज़र की निजी), Notification (FCM)
- Admin Panel: सारी सामग्री, किताबें अपलोड, यूज़र की गतिविधि

## सुरक्षा
- कोई key या पासवर्ड कोड में नहीं है।
- `google-services.json` और `YOUTUBE_API_KEY` सिर्फ़ GitHub Secrets (या local.properties) से आते हैं।
- असली सुरक्षा `firebase/firestore.rules` और `firebase/storage.rules` में है।

## सेटअप का क्रम (फ़ोन से ही हो जाएगा)
1. `docs/1_FIREBASE_SETUP_HI.md` : Firebase बनाना, 3 खाते, Admin, Rules
2. `docs/2_API_SETUP_HI.md` : YouTube key
3. `docs/3_GITHUB_BUILD_HI.md` : GitHub पर डालना और APK बनवाना
4. `docs/4_CONTENT_GUIDE_HI.md` : ऐप में सामग्री भरना, Notification भेजना

## जो अपने-आप चलता है और जो नहीं
- **अपने-आप:** सूर्योदय, सूर्यास्त, राहु काल (गणित से, अनुमानित समय)
- **Admin से भरना होगा:** राशिफल, पर्व, ग्रहण, रोज़ की कथा/श्लोक, किताबें, वीडियो। इनके लिए कोई भरोसेमंद मुफ़्त API नहीं है।
  जहाँ सामग्री नहीं भरी, वहाँ "अभी जोड़ी नहीं गई" वाली खाली स्क्रीन दिखती है।

## Build (कंप्यूटर पर, वैकल्पिक)
Android Studio में फ़ोल्डर खोलें → `local.properties` में `YOUTUBE_API_KEY=...` लिखें →
`app/google-services.json` रखें → Run।

## फ़ोल्डर
```
app/src/main/java/com/mohit/shivarpan/
  core/   साझा चीज़ें (Session, पंचांग गणित, आराध्य सूची)
  data/   Firebase repositories, YouTube API, Admin ढाँचा
  notif/  Notification
  ui/     theme, components, सारी स्क्रीन, admin
firebase/ firestore.rules, storage.rules
docs/     हिंदी गाइड
```
