# 2. YouTube API key (हिंदी)

सिर्फ़ **भजन खोजने** के लिए चाहिए। दर्शन के मंदिर-वीडियो और Admin से जोड़े गए भजन बिना key के भी चलते हैं।
किताबों और बाकी सबके लिए अलग API नहीं चाहिए, `google-services.json` काफ़ी है।

## कदम
1. `console.cloud.google.com` खोलें ("Desktop site" चालू करके), ऊपर प्रोजेक्ट चुनें: वही जो Firebase का है (नाम `shivarpan...`)
2. **APIs & Services → Library** → "YouTube Data API v3" खोजें → **Enable**
3. **APIs & Services → Credentials → Create credentials → API key**
4. बनी हुई key पर टैप करें → **Restrict key**:
   - **Application restrictions → Android apps → Add**
     - Package name: `com.mohit.shivarpan`
     - SHA-1: `09:34:49:8A:59:6C:2C:65:4B:1E:D4:67:04:41:E3:B1:83:93:E1:85`
   - **API restrictions → Restrict key → YouTube Data API v3**
   - Save
5. key कॉपी करें, इसे **सिर्फ़ GitHub Secret** `YOUTUBE_API_KEY` में रखना है (गाइड 3)। चैट या कोड में कहीं नहीं।

## क्यों restrict करना ज़रूरी है
APK के अंदर की key कोई भी निकाल सकता है। restrict होने पर वह किसी और के काम की नहीं रहती।

## रोज़ की सीमा
YouTube हर दिन की मुफ़्त सीमा देता है (हर खोज की क़ीमत ज़्यादा होती है)। इसलिए भजन के पन्ने पर खोज सिर्फ़ तब होती है जब यूज़र खोज दबाए।
