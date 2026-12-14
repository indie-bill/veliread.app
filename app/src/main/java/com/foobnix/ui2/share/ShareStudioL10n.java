package com.foobnix.ui2.share;

import android.content.Context;

import java.util.Locale;

/**
 * Automatic system/app locale labels for the Text Selection Sheet and 10-Edition Quote Card Studio.
 * Covers major overseas & CJK languages natively while keeping Android's 55-language R.string resources
 * for primary verbs (Share, Save, Copy, Bookmark, Cancel, Edit).
 */
public final class ShareStudioL10n {

    public static final class Labels {
        public final String editionFmt;
        public final String ratio;
        public final String grain;
        public final String date;
        public final String qr;
        public final String tapToEdit;
        public final String heroSub;
        public final String readAloud;
        public final String more;
        public final String excerptEyebrow;
        public final String[] editions;

        Labels(String editionFmt, String ratio, String grain, String date, String qr,
               String tapToEdit, String heroSub, String readAloud, String more,
               String excerptEyebrow, String[] editions) {
            this.editionFmt = editionFmt;
            this.ratio = ratio;
            this.grain = grain;
            this.date = date;
            this.qr = qr;
            this.tapToEdit = tapToEdit;
            this.heroSub = heroSub;
            this.readAloud = readAloud;
            this.more = more;
            this.excerptEyebrow = excerptEyebrow;
            this.editions = editions;
        }
    }

    private ShareStudioL10n() {
    }

    public static Labels of(Context context) {
        Locale loc = ShareQuoteCard.activeLocale(context);
        String lang = loc == null ? "en" : loc.getLanguage().toLowerCase(Locale.US);
        String country = loc == null ? "" : loc.getCountry().toUpperCase(Locale.US);
        String script = loc == null ? "" : loc.getScript();

        if ("zh".equals(lang)) {
            boolean trad = "TW".equals(country) || "HK".equals(country) || "MO".equals(country)
                    || "Hant".equalsIgnoreCase(script);
            if (trad) {
                return new Labels(
                        "第 %02d / %02d 款", "畫幅比例", "棉紙紋理", "日期", "下載碼",
                        "點擊卡片可微調文字", "10 款典藏排版 · 附下載二維碼", "朗讀", "更多", "選中摘錄",
                        new String[]{"頭版日曆", "企鵝布面", "邊註手稿", "暗夜活字", "朱砂版畫",
                                "瑞士網格", "牛津藏書", "林間手札", "巴黎詩集", "美術館展簽"}
                );
            }
            return new Labels(
                    "第 %02d / %02d 款", "画幅比例", "棉纸纹理", "日期", "下载码",
                    "点击卡片可微调文字", "10 款典藏排版 · 附下载二维码", "朗读", "更多", "选中摘录",
                    new String[]{"头版日历", "企鹅布面", "边注手稿", "暗夜活字", "朱砂版画",
                            "瑞士网格", "牛津藏书", "林间手札", "巴黎诗集", "美术馆展签"}
            );
        }
        if ("ja".equals(lang)) {
            return new Labels(
                    "第 %02d / %02d 版", "比率", "紙の質感", "日付", "QRコード",
                    "カードをタップして編集", "10種の装丁デザイン · QR付き", "朗読", "その他", "抜粋",
                    new String[]{"日めくり", "ペンギン布装", "余白ノート", "夜想活版", "朱印ポスター",
                            "スイス格子", "オックスフォード", "森林装丁", "詩集ヴェラム", "美術館マット"}
            );
        }
        if ("ko".equals(lang)) {
            return new Labels(
                    "에디션 %02d / %02d", "비율", "종이 질감", "날짜", "QR 코드",
                    "카드를 탭해 문구 수정", "10가지 클래식 카드 · 다운로드 QR", "읽기", "더보기", "발췌",
                    new String[]{"일간지", "펭귄 양장", "여백 노트", "녹턴 활판", "주홍 판화",
                            "스위스 그리드", "옥스퍼드", "보태니컬", "시집 양피지", "갤러리 매트"}
            );
        }
        if ("es".equals(lang)) {
            return new Labels(
                    "EDICIÓN %02d / %02d", "PROPORCIÓN", "Textura", "Fecha", "Código QR",
                    "Toca la tarjeta para editar", "10 ediciones clásicas · QR de descarga", "Leer", "Más", "CITA",
                    new String[]{"Diario", "Clásico", "Margen", "Nocturno", "Cinabrio",
                            "Suizo", "Oxford", "Botánico", "Poemario", "Galería"}
            );
        }
        if ("fr".equals(lang)) {
            return new Labels(
                    "ÉDITION %02d / %02d", "FORMAT", "Grain papier", "Date", "Code QR",
                    "Touchez la carte pour éditer", "10 éditions intemporelles · QR inclus", "Lire", "Plus", "EXTRAIT",
                    new String[]{"Journal", "Toilé", "Marge", "Nocturne", "Cinabre",
                            "Grille suisse", "Oxford", "Botanique", "Recueil", "Galerie"}
            );
        }
        if ("de".equals(lang)) {
            return new Labels(
                    "EDITION %02d / %02d", "FORMAT", "Papierkorn", "Datum", "QR-Code",
                    "Karte zum Bearbeiten tippen", "10 zeitlose Editionen · Download-QR", "Vorlesen", "Mehr", "ZITAT",
                    new String[]{"Feuilleton", "Leinen", "Randnotiz", "Nokturne", "Zinnober",
                            "Schweizer", "Oxford", "Botanik", "Büchlein", "Galerie"}
            );
        }
        if ("ru".equals(lang)) {
            return new Labels(
                    "ИЗДАНИЕ %02d / %02d", "ФОРМАТ", "Текстура", "Дата", "QR-код",
                    "Нажмите на карточку для правки", "10 классических стилей · QR-код", "Озвучить", "Ещё", "ЦИТАТА",
                    new String[]{"Календарь", "Переплёт", "Поля", "Ноктюрн", "Киноварь",
                            "Сетка", "Оксфорд", "Ботаника", "Сборник", "Галерея"}
            );
        }
        if ("pt".equals(lang)) {
            return new Labels(
                    "EDIÇÃO %02d / %02d", "PROPORÇÃO", "Textura", "Data", "QR Code",
                    "Toque no cartão para editar", "10 edições clássicas · QR de download", "Ler", "Mais", "TRECHO",
                    new String[]{"Jornal", "Clássico", "Margem", "Noturno", "Cinábrio",
                            "Grade Suíça", "Oxford", "Botânico", "Caderno", "Galeria"}
            );
        }
        if ("it".equals(lang)) {
            return new Labels(
                    "EDIZIONE %02d / %02d", "FORMATO", "Grana carta", "Data", "Codice QR",
                    "Tocca la scheda per modificare", "10 edizioni classiche · QR download", "Leggi", "Altro", "CITAZIONE",
                    new String[]{"Giornale", "Telato", "Margine", "Notturno", "Cinabro",
                            "Griglia", "Oxford", "Botanico", "Quaderno", "Galleria"}
            );
        }
        if ("ar".equals(lang)) {
            return new Labels(
                    "إصدار %02d / %02d", "النسبة", "ملمس الورق", "التاريخ", "رمز QR",
                    "اضغط على البطاقة للتعديل", "10 تصاميم خالدة · رمز تنزيل", "قراءة", "المزيد", "اقتباس",
                    new String[]{"يومي", "كلاسيكي", "هامش", "ليلي", "قرمزي",
                            "شبكة سويسرية", "أكسفورد", "نباتي", "مخطوطة", "معرض"}
            );
        }
        if ("tr".equals(lang)) {
            return new Labels(
                    "BASKI %02d / %02d", "ORAN", "Kağıt dokusu", "Tarih", "QR Kod",
                    "Düzenlemek için karta dokun", "10 zamansız tasarım · İndirme QR", "Sesli oku", "Diğer", "ALINTI",
                    new String[]{"Gazete", "Klasik", "Kenar", "Gece", "Kızıl",
                            "İsviçre", "Oxford", "Botanik", "Şiir", "Galeri"}
            );
        }
        if ("vi".equals(lang)) {
            return new Labels(
                    "BẢN %02d / %02d", "TỶ LỆ", "Vân giấy", "Ngày", "Mã QR",
                    "Chạm vào thẻ để sửa trích dẫn", "10 mẫu cổ điển · Kèm mã QR tải app", "Đọc to", "Thêm", "TRÍCH DẪN",
                    new String[]{"Nhật báo", "Bìa vải", "Lề sách", "Dạ khúc", "Chu sa",
                            "Lưới Thụy Sĩ", "Oxford", "Thảo mộc", "Tập thơ", "Triển lãm"}
            );
        }
        if ("id".equals(lang)) {
            return new Labels(
                    "EDISI %02d / %02d", "RASIO", "Serat kertas", "Tanggal", "Kode QR",
                    "Ketuk kartu untuk mengedit", "10 edisi klasik · QR unduh", "Bacakan", "Lainnya", "KUTIPAN",
                    new String[]{"Harian", "Klasik", "Margin", "Nokturne", "Merah Bata",
                            "Grid Swiss", "Oxford", "Botani", "Puisi", "Galeri"}
            );
        }
        if ("pl".equals(lang)) {
            return new Labels(
                    "EDYCJA %02d / %02d", "PROPORCJE", "Faktura", "Data", "Kod QR",
                    "Dotknij karty, aby edytować", "10 ponadczasowych kart · Kod QR", "Czytaj", "Więcej", "CYTAT",
                    new String[]{"Gazeta", "Klasyk", "Margines", "Nokturn", "Cynober",
                            "Szwajcarska", "Oksford", "Botanika", "Tomik", "Galeria"}
            );
        }
        if ("uk".equals(lang)) {
            return new Labels(
                    "ВИДАННЯ %02d / %02d", "ФОРМАТ", "Текстура", "Дата", "QR-код",
                    "Торкніться картки для редагування", "10 класичних стилів · QR-код", "Озвучити", "Більше", "ЦИТАТА",
                    new String[]{"Календар", "Палітурка", "Поля", "Ноктюрн", "Кіновар",
                            "Сітка", "Оксфорд", "Ботаніка", "Збірка", "Галерея"}
            );
        }
        if ("hi".equals(lang)) {
            return new Labels(
                    "संस्करण %02d / %02d", "अनुपात", "कागज़ बनावट", "तारीख़", "QR कोड",
                    "संपादन के लिए कार्ड पर टैप करें", "10 क्लासिक कार्ड · डाउनलोड QR", "सुनें", "अधिक", "अंश",
                    new String[]{"दैनिक", "क्लासिक", "हाशिया", "रात्रि", "सिंदूरी",
                            "स्विस ग्रिड", "ऑक्सफ़ोर्ड", "वनस्पति", "काव्य", "गैलरी"}
            );
        }
        if ("th".equals(lang)) {
            return new Labels(
                    "แบบที่ %02d / %02d", "สัดส่วน", "ลายกระดาษ", "วันที่", "คิวอาร์โค้ด",
                    "แตะที่การ์ดเพื่อแก้ไขข้อความ", "10 ดีไซน์คลาสสิก · คิวอาร์ดาวน์โหลด", "อ่านออกเสียง", "เพิ่มเติม", "ข้อความที่เลือก",
                    new String[]{"ปฏิทิน", "ปกผ้า", "ริมหน้ากระดาษ", "ราตรี", "สีชาด",
                            "กริดสวิส", "ออกซ์ฟอร์ด", "พฤกษา", "กวีนิพนธ์", "แกลเลอรี"}
            );
        }
        if ("nl".equals(lang)) {
            return new Labels(
                    "EDITIE %02d / %02d", "VERHOUDING", "Papiernerf", "Datum", "QR-code",
                    "Tik op de kaart om te bewerken", "10 tijdloze edities · Download-QR", "Voorlezen", "Meer", "CITAAT",
                    new String[]{"Dagblad", "Linnen", "Marge", "Nocturne", "Vermiljoen",
                            "Zwitsers", "Oxford", "Botanisch", "Bundel", "Galerie"}
            );
        }
        if ("bn".equals(lang)) {
            return new Labels(
                    "সংস্করণ %02d / %02d", "অনুপাত", "কাগজের টেক্সচার", "তারিখ", "QR কোড",
                    "সম্পাদনা করতে কার্ডে ট্যাপ করুন", "১০টি ক্লাসিক কার্ড · ডাউনলোড QR", "পড়ে শোনান", "আরও", "উদ্ধৃতি",
                    new String[]{"দৈনিক", "ক্লাসিক", "মার্জিন", "রাত্রি", "সিঁদুর",
                            "সুইস গ্রিড", "অক্সফোর্ড", "উদ্ভিদ", "কাব্য", "গ্যালারি"}
            );
        }
        if ("ur".equals(lang)) {
            return new Labels(
                    "ایڈیشن %02d / %02d", "تناسب", "کاغذ کی بناوٹ", "تاریخ", "QR کوڈ",
                    "ترمیم کے لیے کارڈ پر ٹیپ کریں", "10 کلاسک کارڈز · ڈاؤن لوڈ QR", "سنیں", "مزید", "اقتباس",
                    new String[]{"روزنامہ", "کلاسک", "حاشیہ", "شب", "شنگرفی",
                            "سوئس گرڈ", "آکسفورڈ", "نباتاتی", "بیاض", "گیلری"}
            );
        }
        if ("fa".equals(lang)) {
            return new Labels(
                    "نسخه %02d / %02d", "نسبت", "بافت کاغذ", "تاریخ", "کد QR",
                    "برای ویرایش روی کارت بزنید", "۱۰ طرح ماندگار · کد دانلود", "خواندن", "بیشتر", "بریده",
                    new String[]{"روزنامه", "کلاسیک", "حاشیه", "شبانه", "شنگرف",
                            "شبکه سوئیسی", "آکسفورد", "گیاه‌شناسی", "دفترچه", "گالری"}
            );
        }
        if ("fil".equals(lang) || "tl".equals(lang)) {
            return new Labels(
                    "EDISYON %02d / %02d", "SUKAT", "Tekstura", "Petsa", "QR Code",
                    "I-tap ang card upang i-edit", "10 klasikong card · May QR download", "Basahin", "Higit pa", "SIPI",
                    new String[]{"Pahayagan", "Klasiko", "Margin", "Gabi", "Pula",
                            "Swiss Grid", "Oxford", "Botanical", "Tula", "Galeriya"}
            );
        }
        if ("ms".equals(lang)) {
            return new Labels(
                    "EDISI %02d / %02d", "NISBAH", "Tekstur kertas", "Tarikh", "Kod QR",
                    "Ketik kad untuk menyunting", "10 edisi klasik · QR muat turun", "Baca kuat", "Lagi", "PETIKAN",
                    new String[]{"Akhbar", "Klasik", "Jidar", "Malam", "Merah Bata",
                            "Grid Swiss", "Oxford", "Botani", "Puisi", "Galeri"}
            );
        }
        if ("ta".equals(lang)) {
            return new Labels(
                    "பதிப்பு %02d / %02d", "விகிதம்", "தாள் அமைப்பு", "தேதி", "QR குறியீடு",
                    "திருத்த அட்டையைத் தட்டவும்", "10 கிளாசிக் அட்டைகள் · QR குறியீடு", "வாசிக்க", "மேலும்", "மேற்கோள்",
                    new String[]{"நாளிதழ்", "கிளாசிக்", "ஓரம்", "இரவு", "செந்நிறம்",
                            "சுவிஸ்", "ஆக்ஸ்போர்டு", "தாவரவியல்", "கவிதை", "காட்சியகம்"}
            );
        }
        if ("te".equals(lang)) {
            return new Labels(
                    "ఎడిషన్ %02d / %02d", "నిష్పత్తి", "కాగితం ఆకృతి", "తేదీ", "QR కోడ్",
                    "సవరించడానికి కార్డ్‌పై నొక్కండి", "10 క్లాసిక్ కార్డులు · QR కోడ్", "వినండి", "మరిన్ని", "ఉల్లేఖనం",
                    new String[]{"దినపత్రిక", "క్లాసిక్", "మార్జిన్", "రాత్రి", "సిందూరం",
                            "స్విస్", "ఆక్స్‌ఫర్డ్", "వృక్షశాస్త్రం", "కావ్యం", "గ్యాలరీ"}
            );
        }
        if ("mr".equals(lang)) {
            return new Labels(
                    "आवृत्ती %02d / %02d", "गुणोत्तर", "कागद पोत", "तारीख", "QR कोड",
                    "संपादित करण्यासाठी कार्डवर टॅप करा", "10 क्लासिक कार्ड्स · डाउनलोड QR", "ऐका", "अधिक", "अवतरण",
                    new String[]{"दैनिक", "क्लासिक", "समास", "रात्र", "सिंदूरी",
                            "स्विस ग्रिड", "ऑक्सफर्ड", "वनस्पती", "काव्य", "गॅलरी"}
            );
        }
        if ("sw".equals(lang)) {
            return new Labels(
                    "TOLEO %02d / %02d", "UWIANO", "Karatasi", "Tarehe", "Msimbo QR",
                    "Gusa kadi kuhariri nukuu", "Miundo 10 ya kipekee · QR ya kupakua", "Soma", "Zaidi", "NUKUU",
                    new String[]{"Gazeti", "Klasiki", "Ukingo", "Usiku", "Nyekundu",
                            "Gridi", "Oxford", "Mimea", "Shairi", "Matunzio"}
            );
        }
        if ("cs".equals(lang) || "sk".equals(lang)) {
            return new Labels(
                    "EDICE %02d / %02d", "POMĚR", "Struktura", "Datum", "QR kód",
                    "Klepnutím na kartu upravíte text", "10 nadčasových karet · QR ke stažení", "Číst", "Více", "CITÁT",
                    new String[]{"Noviny", "Klasika", "Okraj", "Nokturno", "Rumělka",
                            "Švýcarská", "Oxford", "Botanika", "Sbírka", "Galerie"}
            );
        }
        if ("ro".equals(lang)) {
            return new Labels(
                    "EDIȚIA %02d / %02d", "RAPORT", "Textură", "Dată", "Cod QR",
                    "Atinge cardul pentru editare", "10 ediții clasice · Cod QR", "Citește", "Mai mult", "CITAT",
                    new String[]{"Ziar", "Clasic", "Margine", "Nocturn", "Cinabru",
                            "Elvețian", "Oxford", "Botanic", "Caiet", "Galerie"}
            );
        }
        if ("sv".equals(lang) || "da".equals(lang) || "no".equals(lang) || "nb".equals(lang)) {
            return new Labels(
                    "UTGÅVA %02d / %02d", "FORMAT", "Papperskorn", "Datum", "QR-kod",
                    "Tryck på kortet för att redigera", "10 tidlösa kort · Nedladdnings-QR", "Läs upp", "Mer", "CITAT",
                    new String[]{"Dagblad", "Linne", "Marginal", "Nokturn", "Cinnober",
                            "Schweizisk", "Oxford", "Botanik", "Diktsamling", "Galleri"}
            );
        }
        if ("el".equals(lang)) {
            return new Labels(
                    "ΕΚΔΟΣΗ %02d / %02d", "ΑΝΑΛΟΓΙΑ", "Υφή χαρτιού", "Ημερομηνία", "Κωδικός QR",
                    "Πατήστε την κάρτα για επεξεργασία", "10 κλασικές κάρτες · QR λήψης", "Ανάγνωση", "Περισσότερα", "ΑΠΟΣΠΑΣΜΑ",
                    new String[]{"Εφημερίδα", "Κλασικό", "Περιθώριο", "Νυχτερινό", "Κιννάβαρι",
                            "Ελβετικό", "Οξφόρδη", "Βοτανικό", "Ποιητικό", "Γκαλερί"}
            );
        }
        if ("hu".equals(lang)) {
            return new Labels(
                    "KIADÁS %02d / %02d", "ARÁNY", "Papírtextúra", "Dátum", "QR-kód",
                    "Koppints a kártyára a szerkesztéshez", "10 időtálló kártya · Letöltő QR", "Felolvasás", "Több", "IDÉZET",
                    new String[]{"Napilap", "Klasszikus", "Margó", "Noktürn", "Cinóber",
                            "Svájci", "Oxford", "Botanika", "Füzet", "Galéria"}
            );
        }
        if ("he".equals(lang) || "iw".equals(lang)) {
            return new Labels(
                    "מהדורה %02d / %02d", "יחס", "מרקם נייר", "תאריך", "קוד QR",
                    "לחץ על הכרטיס לעריכה", "10 עיצובים קלאסיים · קוד הורדה", "הקראה", "עוד", "ציטוט",
                    new String[]{"עיתון", "קלאסי", "שוליים", "לילי", "אדום",
                            "רשת שווייצרית", "אוקספורד", "בוטני", "מחברת", "גלריה"}
            );
        }

        // Default English (crisp, museum editorial)
        return new Labels(
                "EDITION %02d / %02d", "RATIO", "Paper Grain", "Date", "QR Code",
                "Tap card to edit passage", "10 timeless editions · Download QR", "Read", "More", "EXCERPT",
                new String[]{"Broadsheet", "Penguin", "Margin", "Nocturne", "Cinnabar",
                        "Swiss Grid", "Oxford", "Botanical", "Chapbook", "Gallery"}
        );
    }

    /** Localized label for Quote Card Studio's 1-tap "Copy Caption + Download Link" action. */
    public static String copyCaptionLabel(Context context) {
        Locale loc = ShareQuoteCard.activeLocale(context);
        String lang = loc == null ? "en" : loc.getLanguage().toLowerCase(Locale.US);
        String country = loc == null ? "" : loc.getCountry().toUpperCase(Locale.US);
        String script = loc == null ? "" : loc.getScript();
        if ("zh".equals(lang)) {
            boolean trad = "TW".equals(country) || "HK".equals(country) || "MO".equals(country)
                    || "Hant".equalsIgnoreCase(script);
            return trad ? "複製書摘配文 + 下載連結" : "复制书摘配文 + 下载链接";
        }
        switch (lang) {
            case "ja": return "引用文とダウンロードURLをコピー";
            case "ko": return "문구 + 다운로드 링크 복사";
            case "es": return "Copiar cita + enlace";
            case "fr": return "Copier citation + lien";
            case "de": return "Zitat + Link kopieren";
            case "ru": return "Копировать цитату + ссылку";
            case "pt": return "Copiar citação + link";
            case "it": return "Copia citazione + link";
            case "ar": return "نسخ الاقتباس + رابط التنزيل";
            case "tr": return "Alıntıyı + Bağlantıyı Kopyala";
            case "vi": return "Sao chép trích dẫn + link tải";
            case "id": return "Salin kutipan + tautan";
            case "pl": return "Kopiuj cytat + link";
            case "uk": return "Копіювати цитату + посилання";
            case "hi": return "उद्धरण + डाउनलोड लिंक कॉपी करें";
            case "th": return "คัดลอกคำคม + ลิงก์ดาวน์โหลด";
            case "nl": return "Citaat + link kopiëren";
            default:   return "Copy Caption + Link";
        }
    }

    public static final class Onboarding {
        public final String eyebrow;
        public final String title;
        public final String body;
        public final String scanCta;
        public final String folderCta;
        public final String scanningToast;

        Onboarding(String eyebrow, String title, String body,
                   String scanCta, String folderCta, String scanningToast) {
            this.eyebrow = eyebrow;
            this.title = title;
            this.body = body;
            this.scanCta = scanCta;
            this.folderCta = folderCta;
            this.scanningToast = scanningToast;
        }
    }

    /** Localized copy for the Home Empty-Shelf 1-tap "Scan Downloads / Pick Folder" paper card. */
    public static Onboarding onboardingOf(Context context) {
        Locale loc = ShareQuoteCard.activeLocale(context);
        String lang = loc == null ? "en" : loc.getLanguage().toLowerCase(Locale.US);
        String country = loc == null ? "" : loc.getCountry().toUpperCase(Locale.US);
        String script = loc == null ? "" : loc.getScript();
        if ("zh".equals(lang)) {
            boolean trad = "TW".equals(country) || "HK".equals(country) || "MO".equals(country)
                    || "Hant".equalsIgnoreCase(script);
            if (trad) {
                return new Onboarding(
                        "本地書架 · 零上傳",
                        "一鍵導入手機中的電子書",
                        "3 秒掃描 Downloads 與 Books 目錄中的 PDF / EPUB，或僅授權單個資料夾。",
                        "一鍵掃描導書", "選擇資料夾", "正在掃描本地電子書…"
                );
            }
            return new Onboarding(
                    "本地书架 · 零上传",
                    "一键导入手机里的电子书",
                    "3 秒扫描 Downloads 与 Books 目录中的 PDF / EPUB，或仅授权单个文件夹。",
                    "一键扫描导书", "选择文件夹", "正在扫描本地电子书…"
            );
        }
        switch (lang) {
            case "ja":
                return new Onboarding("100% ローカル · ゼロ追跡", "端末内の本を本棚に追加",
                        "Downloads 内の PDF / EPUB を一括スキャン、またはフォルダを1つ選択できます。",
                        "Downloads をスキャン", "フォルダを選択", "端末内の本をスキャン中…");
            case "ko":
                return new Onboarding("100% 로컬 · 무추적", "내 기기의 전자책 불러오기",
                        "Downloads 폴더의 PDF / EPUB을 3초 만에 스캔하거나 특정 폴더만 선택하세요.",
                        "Downloads 스캔", "폴더 선택", "로컬 도서를 스캔하는 중…");
            case "es":
                return new Onboarding("100% LOCAL · CERO RASTREO", "Importa tus libros en 3 segundos",
                        "Escanea PDF y EPUB en Descargas automáticamente o elige una sola carpeta.",
                        "Escanear Descargas", "Elegir carpeta", "Escaneando libros locales…");
            case "fr":
                return new Onboarding("100% LOCAL · ZÉRO PISTAGE", "Importez vos PDF et EPUB",
                        "Analysez Téléchargements en 3 secondes ou choisissez un seul dossier.",
                        "Analyser Téléchargements", "Choisir un dossier", "Analyse des livres locaux…");
            case "de":
                return new Onboarding("100% LOKAL · OHNE TRACKING", "Eigene PDFs & EPUBs laden",
                        "Downloads in 3 Sekunden nach Büchern durchsuchen oder einzelnen Ordner wählen.",
                        "Downloads scannen", "Ordner wählen", "Lokale Bücher werden gesucht…");
            case "ru":
                return new Onboarding("100% ЛОКАЛЬНО · БЕЗ СЛЕЖКИ", "Добавьте свои книги на полку",
                        "Найдите PDF и EPUB в «Загрузках» за 3 секунды или выберите одну папку.",
                        "Сканировать Загрузки", "Выбрать папку", "Поиск книг на устройстве…");
            case "pt":
                return new Onboarding("100% LOCAL · ZERO RASTREIO", "Traga seus PDFs e EPUBs",
                        "Escaneie a pasta Downloads em 3 segundos ou escolha apenas uma pasta.",
                        "Escanear Downloads", "Escolher pasta", "Procurando livros locais…");
            case "it":
                return new Onboarding("100% LOCALE · ZERO TRACCIAMENTO", "Importa i tuoi PDF ed EPUB",
                        "Scansiona Download in 3 secondi oppure scegli una singola cartella.",
                        "Scansiona Download", "Scegli cartella", "Ricerca libri locali…");
            case "ar":
                return new Onboarding("محلي 100% · بدون تتبع", "أضف كتبك من جهازك فوراً",
                        "افحص مجلد التنزيلات بحثاً عن PDF وEPUB في ثوانٍ أو اختر مجلداً محدداً.",
                        "فحص التنزيلات", "اختيار مجلد", "جارٍ البحث عن الكتب المحلية…");
            default:
                return new Onboarding(
                        "YOUR BOOKS · 100% LOCAL",
                        "Bring your PDFs & EPUBs onto the shelf",
                        "Scan Downloads & Books in 3 seconds, or pick a single folder with zero broad permissions.",
                        "Scan Downloads", "Pick Folder", "Scanning local books…"
                );
        }
    }
}
