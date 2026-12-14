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

        // Default English (crisp, museum editorial)
        return new Labels(
                "EDITION %02d / %02d", "RATIO", "Paper Grain", "Date", "QR Code",
                "Tap card to edit passage", "10 timeless editions · Download QR", "Read", "More", "EXCERPT",
                new String[]{"Broadsheet", "Penguin", "Margin", "Nocturne", "Cinnabar",
                        "Swiss Grid", "Oxford", "Botanical", "Chapbook", "Gallery"}
        );
    }
}
