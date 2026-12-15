/**
 * The 55 locales declared by the Android app resources, in the same order.
 * Native names and the strings below come from the app, not from a translation service.
 */

export interface AppLanguage {
  code: string;
  htmlCode: string;
  label: string;
  rtl: boolean;
  strings: { download: string; books: string; library: string; language: string; settings: string };
}

export const appLanguages: AppLanguage[] = [
  { code: "ar", htmlCode: "ar", label: "العربية", rtl: true, strings: { download: "تحميل", books: "كتب", library: "المكتبة", language: "لغة", settings: "الإعدادات" } },
  { code: "be", htmlCode: "be", label: "Беларуская", rtl: false, strings: { download: "Спампаваць", books: "Кнігі", library: "Бібліятэка", language: "Мове", settings: "Налады" } },
  { code: "bg", htmlCode: "bg", label: "Български", rtl: false, strings: { download: "Изтегли", books: "Книги", library: "Библиотека", language: "Език", settings: "Настройки" } },
  { code: "bn", htmlCode: "bn", label: "বাংলা", rtl: false, strings: { download: "ডাউনলোড", books: "বই", library: "লাইব্রেরি", language: "ভাষা", settings: "সেটিংস" } },
  { code: "ca", htmlCode: "ca", label: "Català", rtl: false, strings: { download: "Baixa", books: "Llibres", library: "Biblioteca", language: "Idioma", settings: "Configuració" } },
  { code: "cs", htmlCode: "cs", label: "Čeština", rtl: false, strings: { download: "Stáhnout", books: "Knihy", library: "Knihovna", language: "Jazyk", settings: "Nastavení" } },
  { code: "de", htmlCode: "de", label: "Deutsch", rtl: false, strings: { download: "Herunterladen", books: "Bücher", library: "Bibliothek", language: "Sprache", settings: "Einstellungen" } },
  { code: "el", htmlCode: "el", label: "Ελληνικά", rtl: false, strings: { download: "Κατεβάστε", books: "Βιβλία", library: "Βιβλιοθήκη", language: "Γλώσσα", settings: "Ρυθμίσεις" } },
  { code: "es", htmlCode: "es", label: "Español", rtl: false, strings: { download: "Descargar", books: "Libros", library: "Librería", language: "Idioma", settings: "Ajustes" } },
  { code: "eu", htmlCode: "eu", label: "Euskara", rtl: false, strings: { download: "Deskargatu", books: "Liburuak", library: "Liburutegia", language: "Hizkuntza", settings: "Ezarpenak" } },
  { code: "fa", htmlCode: "fa", label: "فارسی", rtl: true, strings: { download: "دانلود", books: "کتاب ها", library: "کتابخانه", language: "زبان", settings: "تنظیمات" } },
  { code: "fi", htmlCode: "fi", label: "Suomi", rtl: false, strings: { download: "Lataa", books: "Kirjat", library: "Kirjasto", language: "Kieli", settings: "Asetukset" } },
  { code: "fil", htmlCode: "fil", label: "Filipino", rtl: false, strings: { download: "I-download", books: "Mga Aklat", library: "Library", language: "Wika", settings: "Mga Setting" } },
  { code: "fr", htmlCode: "fr", label: "Français", rtl: false, strings: { download: "Télécharger", books: "Livres", library: "Bibliothèque", language: "Langue", settings: "Paramètres" } },
  { code: "ga", htmlCode: "ga", label: "Gaeilge", rtl: false, strings: { download: "Íoslódáil", books: "Leabhair", library: "Leabharlann", language: "Teanga", settings: "Socruithe" } },
  { code: "gl", htmlCode: "gl", label: "Galego", rtl: false, strings: { download: "Descargar", books: "Libros", library: "Biblioteca", language: "Idioma", settings: "Axustes" } },
  { code: "gu", htmlCode: "gu", label: "ગુજરાતી", rtl: false, strings: { download: "ડાઉનલોડ કરો", books: "પુસ્તકો", library: "લાઇબ્રેરી", language: "ભાષા", settings: "સેટિંગ્સ" } },
  { code: "he", htmlCode: "he", label: "עברית", rtl: true, strings: { download: "הורד", books: "ספרים", library: "ספריה", language: "שפה", settings: "הגדרות" } },
  { code: "hi", htmlCode: "hi", label: "हिन्दी", rtl: false, strings: { download: "डाउनलोड", books: "पुस्तकें", library: "पुस्तकालय", language: "भाषा", settings: "समायोजन" } },
  { code: "hu", htmlCode: "hu", label: "Magyar", rtl: false, strings: { download: "Letöltés", books: "Könyvek", library: "Könyvtár", language: "Nyelv", settings: "Beállítások" } },
  { code: "id", htmlCode: "id", label: "Bahasa Indonesia", rtl: false, strings: { download: "Unduh", books: "Buku", library: "Perpustakaan", language: "Bahasa", settings: "Pengaturan" } },
  { code: "it", htmlCode: "it", label: "Italiano", rtl: false, strings: { download: "Scaricare", books: "Libri", library: "Libreria", language: "Lingua", settings: "Impostazioni" } },
  { code: "iw", htmlCode: "he", label: "עברית", rtl: true, strings: { download: "הורד", books: "ספרים", library: "ספריה", language: "שפה", settings: "הגדרות" } },
  { code: "ja", htmlCode: "ja", label: "日本語", rtl: false, strings: { download: "ダウンロード", books: "書籍", library: "ライブラリ", language: "言語", settings: "設定" } },
  { code: "kk", htmlCode: "kk", label: "Қазақша", rtl: false, strings: { download: "Жүктеу", books: "Кітаптар", library: "Кітапхана", language: "Тіл", settings: "Параметрлерін таңдаңыз" } },
  { code: "kn", htmlCode: "kn", label: "ಕನ್ನಡ", rtl: false, strings: { download: "ಡೌನ್ಲೋಡ್", books: "ಪುಸ್ತಕಗಳು", library: "ಲೈಬ್ರರಿ", language: "ಭಾಷೆ", settings: "ಸೆಟ್ಟಿಂಗ್ಗಳು" } },
  { code: "ko", htmlCode: "ko", label: "한국어", rtl: false, strings: { download: "다운로드", books: "서적", library: "라이브러리", language: "언어", settings: "설정" } },
  { code: "la", htmlCode: "la", label: "Latina", rtl: false, strings: { download: "Trahere", books: "Libri", library: "Librarium", language: "Lingua", settings: "Occasus" } },
  { code: "lt", htmlCode: "lt", label: "Lietuvių", rtl: false, strings: { download: "Atsisiųsti", books: "Knygos", library: "Biblioteka", language: "Kalba", settings: "Nustatymai" } },
  { code: "ml", htmlCode: "ml", label: "മലയാളം", rtl: false, strings: { download: "ഡൗൺലോഡ്", books: "പുസ്തകങ്ങൾ", library: "പുസ്തകശാല", language: "ഭാഷ", settings: "ക്രമീകരണങ്ങൾ" } },
  { code: "mr", htmlCode: "mr", label: "मराठी", rtl: false, strings: { download: "डाउनलोड करा", books: "पुस्तके", library: "लायब्ररी", language: "भाषा", settings: "सेटिंग्ज" } },
  { code: "ms", htmlCode: "ms", label: "Bahasa Melayu", rtl: false, strings: { download: "Muat turun", books: "Buku", library: "Perpustakaan", language: "Bahasa", settings: "Tetapan" } },
  { code: "my", htmlCode: "my", label: "မြန်မာ", rtl: false, strings: { download: "ဒေါင်းလုဒ်", books: "စာအုပ်များ", library: "စာကြည့်တိုက်", language: "ဘာသာစကား", settings: "ဆက်တင်များ" } },
  { code: "ne", htmlCode: "ne", label: "नेपाली", rtl: false, strings: { download: "डाउनलोड गर्नुहोस्", books: "पुस्तकहरू", library: "लाइब्रेरी", language: "भाषा", settings: "सेटिङहरू" } },
  { code: "nl", htmlCode: "nl", label: "Nederlands", rtl: false, strings: { download: "Download", books: "Boeken", library: "Bibliotheek", language: "Taal", settings: "Instellingen" } },
  { code: "no", htmlCode: "no", label: "Norsk", rtl: false, strings: { download: "Nedlasting", books: "Bøker", library: "Bibliotek", language: "Språk", settings: "Innstillinger" } },
  { code: "pa", htmlCode: "pa", label: "ਪੰਜਾਬੀ", rtl: false, strings: { download: "ਡਾਊਨਲੋਡ", books: "ਕਿਤਾਬਾਂ", library: "ਲਾਇਬ੍ਰੇਰੀ", language: "ਭਾਸ਼ਾ", settings: "ਸੈਟਿੰਗਾਂ" } },
  { code: "pl", htmlCode: "pl", label: "Polski", rtl: false, strings: { download: "Pobieranie", books: "Książki", library: "Biblioteka", language: "Język", settings: "Ustawienia" } },
  { code: "pt", htmlCode: "pt", label: "Português", rtl: false, strings: { download: "Download", books: "Livros", library: "Biblioteca", language: "Idioma", settings: "Configurações" } },
  { code: "ro", htmlCode: "ro", label: "Română", rtl: false, strings: { download: "Descarca", books: "Cărți", library: "Bibliotecă", language: "Limba", settings: "Setări" } },
  { code: "ru", htmlCode: "ru", label: "Русский", rtl: false, strings: { download: "Скачать", books: "Книги", library: "Библиотека", language: "Язык", settings: "Настройки" } },
  { code: "sc", htmlCode: "sc", label: "Sardu", rtl: false, strings: { download: "Iscàrriga", books: "Libros", library: "Biblioteca", language: "Limba", settings: "Impostatziones" } },
  { code: "sk", htmlCode: "sk", label: "Slovenčina", rtl: false, strings: { download: "Stiahnuť", books: "Knihy", library: "Knižnica", language: "Jazyk", settings: "Nastavenia" } },
  { code: "sv", htmlCode: "sv", label: "Svenska", rtl: false, strings: { download: "Ladda ner", books: "Böcker", library: "Bibliotek", language: "Språk", settings: "Inställningar" } },
  { code: "sw", htmlCode: "sw", label: "Kiswahili", rtl: false, strings: { download: "Pakua", books: "Vitabu", library: "Maktaba", language: "Lugha", settings: "Mipangilio" } },
  { code: "ta", htmlCode: "ta", label: "தமிழ்", rtl: false, strings: { download: "பதிவிறக்கம்", books: "புத்தகங்கள்", library: "நூலகம்", language: "மொழி", settings: "அமைப்புகள்" } },
  { code: "te", htmlCode: "te", label: "తెలుగు", rtl: false, strings: { download: "డౌన్లోడ్", books: "పుస్తకాలు", library: "లైబ్రరీ", language: "భాష", settings: "సెట్టింగ్లు" } },
  { code: "th", htmlCode: "th", label: "ไทย", rtl: false, strings: { download: "ดาวน์โหลด", books: "หนังสือ", library: "ห้องสมุด", language: "ภาษา", settings: "การตั้งค่า" } },
  { code: "tr", htmlCode: "tr", label: "Türkçe", rtl: false, strings: { download: "İndir", books: "Kitaplar", library: "Kütüphane", language: "Dil", settings: "Ayarlar" } },
  { code: "uk", htmlCode: "uk", label: "Українська", rtl: false, strings: { download: "Завантажити", books: "Книжки", library: "Бібліотека", language: "Мова", settings: "Налаштування" } },
  { code: "ur", htmlCode: "ur", label: "اردو", rtl: true, strings: { download: "ڈاؤن لوڈ کریں", books: "کتابیں", library: "لائبریری", language: "زبان", settings: "ترتیبات" } },
  { code: "uz", htmlCode: "uz", label: "Oʻzbekcha", rtl: false, strings: { download: "Yuklab olish", books: "Kitoblar", library: "Kutubxona", language: "Til", settings: "Sozlamalar" } },
  { code: "vi", htmlCode: "vi", label: "Tiếng Việt", rtl: false, strings: { download: "Tải về", books: "Sách", library: "Thư viện", language: "Ngôn ngữ", settings: "Cài đặt" } },
  { code: "zh-rCN", htmlCode: "zh-CN", label: "简体中文", rtl: false, strings: { download: "下载", books: "书籍", library: "书库", language: "语言", settings: "设置" } },
  { code: "zh-rTW", htmlCode: "zh-TW", label: "繁體中文", rtl: false, strings: { download: "下載", books: "書籍", library: "書架", language: "語言", settings: "設置" } },
];
