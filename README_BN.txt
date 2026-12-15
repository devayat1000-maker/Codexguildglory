CODEX AYAT Android Studio Project

ফিচার:
- কালো glossy UI, red border, CODEX AYAT logo
- Telegram JOIN: https://t.me/CODEX_AYAT
- Minus button এবং draggable floating bubble
- অ্যাপ চালু হলেই GitHub repository থেকে AYAT_GUILD_GLORY_V21.zip auto-download
- Terminal-এ download status, progress, success/failure log
- RESTART = নতুন করে ZIP download
- CLEAR এবং COPY LOG
- ZIP app-specific Downloads folder-এ সেভ হয়
- কোনো Python code execute করা হয় না; শুধু ZIP download করা হয়

ডাউনলোড সোর্স:
https://github.com/talharishalat-sketch/Ayat/raw/refs/heads/main/AYAT_GUILD_GLORY_V21.zip

Android Studio:
1. ZIP Extract করুন।
2. Android Studio > Open > extracted CODEX_AYAT_AndroidStudio folder.
3. Gradle Sync করুন।
4. Gradle JDK 17 ব্যবহার করুন।
5. Run করুন।

নোট:
- DownloadManager ডাউনলোডটি Android system service দিয়ে করে; অ্যাপ বন্ধ/মিনিমাইজ হলেও ডাউনলোড চলতে পারে।
- ZIP app-specific external Downloads folder-এ থাকবে; অন্য অ্যাপের Files view-এ সব ডিভাইসে দেখা নাও যেতে পারে।
- Terminal শুধু download log দেখায়; SEND/quick buttons কোনো shell command বা Python script চালায় না।
- Bot engine বা ZIP-এর ভিতরের code run করা হয় না।
