# 3. GitHub पर डालना और APK बनवाना (फ़ोन + Termux)

## कदम 1: ZIP खोलना (Termux में)
```
pkg install git unzip -y
termux-setup-storage
cd ~
unzip ~/storage/downloads/Shivarpan.zip
cd Shivarpan
```
(ZIP का नाम या जगह अलग हो तो उसके अनुसार बदलें)

## कदम 2: GitHub पर नई repo
GitHub में नई **Private** repo बनाएँ, जैसे `shivarpan`। Private ही रखें।

## कदम 3: Secrets डालना (push से पहले)
Repo → **Settings → Secrets and variables → Actions → New repository secret**

| नाम (बिल्कुल ऐसे) | मान |
|---|---|
| `GOOGLE_SERVICES_JSON` | डाउनलोड की हुई `google-services.json` फ़ाइल की **पूरी** सामग्री (खोलकर सब कॉपी करें) |
| `YOUTUBE_API_KEY` | YouTube की key |

## कदम 4: push करना
```
git init
git branch -M main
git add .
git commit -m "Shivarpan पहला संस्करण"
git remote add origin https://github.com/mohitbokde/shivarpan.git
git push -u origin main
```
(पासवर्ड की जगह GitHub का **Personal Access Token** माँगा जाएगा)

> `google-services.json` फ़ाइल को `app/` में रखने की ज़रूरत नहीं और git में डालनी भी नहीं है। `.gitignore` उसे रोक देता है।

## कदम 5: APK लेना
Repo → **Actions** → ऊपर वाला "Shivarpan APK बनाओ" → पूरा होने पर नीचे **Artifacts → Shivarpan-APK** डाउनलोड करें (ZIP में `app-debug.apk` होगा) → इंस्टॉल करें।

पहली बार लगभग 6 से 10 मिनट लगते हैं।

## अगर build फ़ेल हो
Actions में लाल ✗ पर टैप करें → जो लाल पंक्ति दिखे, उसका स्क्रीनशॉट मुझे भेज दें। मैं ठीक कर दूँगा।

## पहली बार ऐप खोलने पर
- अगर "सेटअप अधूरा" दिखे: `GOOGLE_SERVICES_JSON` secret नहीं पहुँचा। नाम जाँचें, फिर Actions में "Re-run" करें।
- Admin पासवर्ड डालें → नीचे "प्रोफ़ाइल" में **Admin Panel** दिखेगा।
