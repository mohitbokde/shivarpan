# 1. Firebase सेटअप (हिंदी, कदम-दर-कदम)

फ़ोन के ब्राउज़र में `console.firebase.google.com` खोलें। ज़रूरत हो तो ब्राउज़र के मेन्यू से **"Desktop site"** चालू करें।

## कदम 1: Android ऐप जोड़ें और google-services.json लें
1. अपना प्रोजेक्ट खोलें → Android आइकन (या "Add app" → Android)
2. **Package name:** `com.mohit.shivarpan` (बिल्कुल ऐसे ही)
3. Nickname: `शिवार्पण`
4. **SHA-1:** अभी खाली छोड़ सकते हैं (पर YouTube key की सुरक्षा के लिए नीचे "कदम 7" देखें)
5. Register app → **Download google-services.json**

## कदम 2: Authentication
1. बाएँ मेन्यू: **Build → Authentication → Get started**
2. **Sign-in method → Email/Password → Enable → Save**
   (ध्यान दें: "Email link" वाला विकल्प बंद रहे)

## कदम 3: तीन खाते बनाना (यही तीन पासवर्ड हैं)
Authentication → **Users → Add user**। ईमेल नकली हैं, यूज़र को कभी दिखते नहीं:

| ईमेल | पासवर्ड |
|---|---|
| `admin@shivarpan.app` | Admin का पासवर्ड (लंबा रखें, कम से कम 8 अक्षर, जैसे `Mahadev@2026Ram`) |
| `user1@shivarpan.app` | User 1 का पासवर्ड |
| `user2@shivarpan.app` | User 2 का पासवर्ड |

**तीनों पासवर्ड अलग-अलग हों**, वरना ऐप पहचान नहीं पाएगा कि कौन है।
ऐप पासवर्ड से खाता पहचानता है, इसलिए "RAM" जैसा छोटा पासवर्ड न रखें (Firebase 6 अक्षर से कम लेता भी नहीं)।

लिस्ट में अब हर खाते के आगे **User UID** (लंबा कोड) दिखेगा। **admin वाले खाते का UID कॉपी करके रखें।**

## कदम 4: Firestore Database
1. **Build → Firestore Database → Create database**
2. Location: **asia-south1 (Mumbai)** चुनें
3. **Production mode** चुनें → Create

## कदम 5: Admin बनाना (सबसे ज़रूरी)
Firestore में → **Start collection**
- Collection ID: `admins`
- Document ID: **admin खाते का UID** (कदम 3 में कॉपी किया हुआ)
- Field: `role` (string) = `admin` → Save

बस इसी दस्तावेज़ से ऐप जानता है कि कौन Admin है। ऐप के अंदर से इसे कोई नहीं बदल सकता।

## कदम 6: Rules चिपकाना
1. Firestore → **Rules** टैब → सब मिटाकर `firebase/firestore.rules` की पूरी सामग्री चिपकाएँ → **Publish**
2. **Build → Storage → Get started** (अगर Blaze प्लान माँगे, तो नीचे का नोट देखें)
3. Storage → **Rules** टैब → `firebase/storage.rules` की सामग्री चिपकाएँ → **Publish**

> **Storage का नोट:** कई खातों में Storage चालू करने के लिए Blaze (pay-as-you-go) प्लान और कार्ड माँगा जाता है। फ़्री सीमा के अंदर चार्ज नहीं लगता, पर यह आपका फ़ैसला है। अगर नहीं करना, तो किताबें ऐप में नहीं चढ़ेंगी, बाकी सब चलेगा।
> इसका एक विकल्प: किसी भी सार्वजनिक जगह (जैसे archive.org) पर रखी PDF का सीधा लिंक Admin Panel में "PDF फ़ाइल" के लिंक वाले डिब्बे में डाल दें।

## कदम 7 (सुझाव): SHA-1 जोड़ना
इस प्रोजेक्ट का signing key हमेशा एक ही है। उसका SHA-1:

`09:34:49:8A:59:6C:2C:65:4B:1E:D4:67:04:41:E3:B1:83:93:E1:85`

Firebase → Project settings → आपका Android ऐप → **Add fingerprint** → ये चिपकाएँ।
यही SHA-1 YouTube key को "Android apps" तक सीमित करने में भी लगेगा (गाइड 2)।

## कदम 8: Cloud Messaging
अलग से कुछ चालू नहीं करना। Notification भेजने का तरीका गाइड 4 में है।
