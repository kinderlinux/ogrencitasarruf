package com.ogrencitasarruf.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.ogrencitasarruf.app.ui.theme.*

data class NamedColor(
    val key: String,
    val name: String,
    val lightColor: Color,
    val darkColor: Color
)

data class NamedIcon(
    val key: String,
    val name: String,
    val keywords: String,
    val icon: ImageVector
)

object CategoryVisuals {

    val paletteColors = listOf(
        NamedColor("sage", "Adaçayı", AccentSageLight, AccentSageDark),
        NamedColor("forest", "Orman", AccentForestLight, AccentForestDark),
        NamedColor("emerald", "Zümrüt", AccentEmeraldLight, AccentEmeraldDark),
        NamedColor("mint", "Nane", AccentMintLight, AccentMintDark),
        NamedColor("teal", "Camgöbeği", AccentTealLight, AccentTealDark),
        NamedColor("cyan", "Deniz Mavi", AccentCyanLight, AccentCyanDark),
        NamedColor("sky", "Gök Mavi", AccentSkyLight, AccentSkyDark),
        NamedColor("cobalt", "Kobalt Mavi", AccentCobaltLight, AccentCobaltDark),
        NamedColor("indigo", "Çivit Mavi", AccentIndigoLight, AccentIndigoDark),
        NamedColor("navy", "Lacivert", AccentNavyLight, AccentNavyDark),
        NamedColor("purple", "Mor", AccentPurpleLight, AccentPurpleDark),
        NamedColor("plum", "Mürdüm", AccentPlumLight, AccentPlumDark),
        NamedColor("berry", "Böğürtlen", AccentBerryLight, AccentBerryDark),
        NamedColor("rose", "Gül", AccentRoseLight, AccentRoseDark),
        NamedColor("ruby", "Yakut", AccentRubyLight, AccentRubyDark),
        NamedColor("terracotta", "Toprak", AccentTerracottaLight, AccentTerracottaDark),
        NamedColor("coral", "Mercan", AccentCoralLight, AccentCoralDark),
        NamedColor("amber", "Kehribar", AccentAmberLight, AccentAmberDark),
        NamedColor("orange", "Turuncu", AccentOrangeLight, AccentOrangeDark),
        NamedColor("ochre", "Zağfaran", AccentOchreLight, AccentOchreDark),
        NamedColor("olive", "Zeytin", AccentOliveLight, AccentOliveDark),
        NamedColor("slate", "Arduvaz", AccentSlateLight, AccentSlateDark),
        NamedColor("charcoal", "Kömür", AccentCharcoalLight, AccentCharcoalDark),
        NamedColor("bronze", "Tunç", AccentBronzeLight, AccentBronzeDark)
    )

    fun colorFor(colorKey: String, isDark: Boolean = false): Color {
        val found = paletteColors.find { it.key == colorKey } ?: paletteColors.find { it.key == "slate" }!!
        return if (isDark) found.darkColor else found.lightColor
    }

    val selectableColors: List<Pair<String, String>> = paletteColors.map { it.key to it.name }

    // Comprehensive embedded icon collection (Icons.Outlined)
    val allIcons: List<NamedIcon> = listOf(
        // Food & Drink
        NamedIcon("restaurant", "Yemek", "food restaurant eatery tabak", Icons.Outlined.Restaurant),
        NamedIcon("local_cafe", "Kahve & Kafe", "cafe coffee drink kafe icecek", Icons.Outlined.LocalCafe),
        NamedIcon("shopping_cart", "Market", "market shopping cart alisveris", Icons.Outlined.ShoppingCart),
        NamedIcon("shopping_bag", "Alışveriş", "bag canta elbiseler magaza", Icons.Outlined.ShoppingBag),
        NamedIcon("local_pizza", "Pizza", "pizza fast food yemek", Icons.Outlined.LocalPizza),
        NamedIcon("bakery_dining", "Fırın & Pasta", "firin ekmek pasta tatli", Icons.Outlined.BakeryDining),
        NamedIcon("local_bar", "İçecek & Bar", "bar kokteyl icecek", Icons.Outlined.LocalBar),
        NamedIcon("fastfood", "Fast Food", "burger patates fast food", Icons.Outlined.Fastfood),
        NamedIcon("ramen_dining", "Çorba & Noodle", "corba noodle yemek", Icons.Outlined.RamenDining),
        NamedIcon("takeout_dining", "Paket Servis", "paket yemek siparis", Icons.Outlined.TakeoutDining),
        NamedIcon("kitchen", "Mutfak", "buzdolabi mutfak ocak", Icons.Outlined.Kitchen),
        NamedIcon("dinner_dining", "Akşam Yemeği", "dinner sofra yemek", Icons.Outlined.DinnerDining),
        NamedIcon("breakfast_dining", "Kahvaltı", "kahvalti yumurta tost", Icons.Outlined.BreakfastDining),

        // Transport & Travel
        NamedIcon("directions_bus", "Otobüs", "bus otobus toplu tasima", Icons.Outlined.DirectionsBus),
        NamedIcon("directions_car", "Araba & Taksi", "car araba taksi oto", Icons.Outlined.DirectionsCar),
        NamedIcon("directions_subway", "Metro & Tramvay", "subway metro tren", Icons.Outlined.DirectionsSubway),
        NamedIcon("train", "Tren", "train tren banliyo", Icons.Outlined.Train),
        NamedIcon("directions_bike", "Bisiklet", "bike bisiklet surus", Icons.Outlined.DirectionsBike),
        NamedIcon("two_wheeler", "Motosiklet", "motor scooter motosiklet", Icons.Outlined.TwoWheeler),
        NamedIcon("local_taxi", "Taksi", "taksi dolmus uber", Icons.Outlined.LocalTaxi),
        NamedIcon("electric_scooter", "E-Scooter", "scooter marti binbin", Icons.Outlined.ElectricScooter),
        NamedIcon("commute", "Ulaşım Genel", "yol ulasim seyahat", Icons.Outlined.Commute),
        NamedIcon("local_gas_station", "Benzin & Yakıt", "benzin mazot otogaz yakit", Icons.Outlined.LocalGasStation),
        NamedIcon("flight", "Uçak & Seyahat", "flight ucak bilet seyahat", Icons.Outlined.Flight),
        NamedIcon("flight_takeoff", "Kalkış", "ucak kalkis seyahat", Icons.Outlined.FlightTakeoff),
        NamedIcon("luggage", "Bavul & Bagaj", "bavul bagaj seyahat valiz", Icons.Outlined.Luggage),
        NamedIcon("map", "Harita", "harita navigasyon yol", Icons.Outlined.Map),
        NamedIcon("explore", "Keşif & Pusula", "pusula kesif gezi", Icons.Outlined.Explore),
        NamedIcon("navigation", "Navigasyon", "navigasyon yol pusula", Icons.Outlined.Navigation),

        // Home & Housing & Bills
        NamedIcon("home", "Ev & Yurt", "ev yurt kira konut", Icons.Outlined.Home),
        NamedIcon("house", "Müstakil Ev", "ev konak bati", Icons.Outlined.House),
        NamedIcon("apartment", "Apartman & Daire", "daire site bina yurt", Icons.Outlined.Apartment),
        NamedIcon("cottage", "Köy Evi / Yazlık", "yazlik kiralik ev", Icons.Outlined.Cottage),
        NamedIcon("receipt", "Fatura", "fatura fis elektrik su gaz", Icons.Outlined.Receipt),
        NamedIcon("receipt_long", "Fiş & Fatura", "fis dekont fatura", Icons.Outlined.ReceiptLong),
        NamedIcon("lightbulb", "Elektrik & Işık", "elektrik fatura ampul isik", Icons.Outlined.Lightbulb),
        NamedIcon("water_drop", "Su Faturaları", "su fatura damla", Icons.Outlined.WaterDrop),
        NamedIcon("bolt", "Doğalgaz / Enerji", "enerji elektrik gaz fatura", Icons.Outlined.Bolt),
        NamedIcon("king_bed", "Mobilya & Yatak", "yatak mobilya nevresim", Icons.Outlined.KingBed),
        NamedIcon("cleaning_services", "Temizlik", "temizlik deterjan hijyen", Icons.Outlined.CleaningServices),

        // Education & Books
        NamedIcon("menu_book", "Kitap", "kitap ders kütüphane okuma", Icons.Outlined.MenuBook),
        NamedIcon("auto_stories", "Ders Kitabı", "ders notu hikaye kitap", Icons.Outlined.AutoStories),
        NamedIcon("edit", "Kırtasiye & Kalem", "kalem kirtasiye yazi not", Icons.Outlined.Edit),
        NamedIcon("school", "Okul & Okul Harçlığı", "okul burs diploma universite", Icons.Outlined.School),
        NamedIcon("psychology", "Zihin & Öğrenme", "zihin akil ders kurs", Icons.Outlined.Psychology),
        NamedIcon("science", "Laboratuvar & Deney", "kimya fizik laboratuvar", Icons.Outlined.Science),
        NamedIcon("biotech", "Biyoloji & Araştırma", "biyoloji mikroskop gen", Icons.Outlined.Biotech),
        NamedIcon("calculate", "Hesap Makinesi & Matematik", "hesap mat matematik", Icons.Outlined.Calculate),
        NamedIcon("history_edu", "Tarih & Sertifika", "sertifika diploma tarih", Icons.Outlined.HistoryEdu),

        // Technology & Comm
        NamedIcon("devices", "Teknoloji", "teknoloji cihaz bilgisayar telefon", Icons.Outlined.Devices),
        NamedIcon("phone_android", "Telefon", "telefon hat cep fatura", Icons.Outlined.PhoneAndroid),
        NamedIcon("wifi", "İnternet & Wi-Fi", "internet wifi modem hat", Icons.Outlined.Wifi),
        NamedIcon("subscriptions", "Abonelikler", "abonelik netflix spotify dijital", Icons.Outlined.Subscriptions),
        NamedIcon("computer", "Bilgisayar & Laptop", "laptop bilgisayar pc", Icons.Outlined.Computer),
        NamedIcon("tv", "Televizyon", "tv ekran monitor yayin", Icons.Outlined.Tv),
        NamedIcon("headphones", "Kulaklık & Müzik", "kulaklik ses muzik", Icons.Outlined.Headphones),
        NamedIcon("speaker", "Hoparlör", "hoparlor ses ses sitemi", Icons.Outlined.Speaker),
        NamedIcon("smartphone", "Akıllı Telefon", "mobil telefon cep", Icons.Outlined.Smartphone),
        NamedIcon("watch", "Saat & Saat Teknolojisi", "saat akilli saat", Icons.Outlined.Watch),
        NamedIcon("camera_alt", "Kamera & Fotoğraf", "kamera fotograf cekim", Icons.Outlined.CameraAlt),
        NamedIcon("mic", "Mikrofon & Ses Kaydı", "mikrofon ses podcast", Icons.Outlined.Mic),

        // Personal & Health
        NamedIcon("checkroom", "Giyim & Elbise", "giyim elbise kiyafet ayakkabi", Icons.Outlined.Checkroom),
        NamedIcon("spa", "Kişisel Bakım", "bakim berber kuafor kozmetik", Icons.Outlined.Spa),
        NamedIcon("medical_services", "Sağlık & İlaç", "saglik hastane eczane doktor", Icons.Outlined.MedicalServices),
        NamedIcon("fitness_center", "Spor & Fitness", "spor salon fitness vucut", Icons.Outlined.FitnessCenter),
        NamedIcon("clean_hands", "Hijyen", "hijyen el yikama sabun", Icons.Outlined.CleanHands),
        NamedIcon("sanitizer", "Dezenfektan", "kolonya dezenfektan eczane", Icons.Outlined.Sanitizer),
        NamedIcon("local_pharmacy", "Eczane", "eczane ilac recete", Icons.Outlined.LocalPharmacy),
        NamedIcon("vaccines", "Aşı & Test", "asi test doktor saglik", Icons.Outlined.Vaccines),
        NamedIcon("content_cut", "Kuaför & Berber", "berber makas kuafor sac", Icons.Outlined.ContentCut),
        NamedIcon("face", "Cilt Bakımı", "yuz cilt makyaj kozmetik", Icons.Outlined.Face),

        // Entertainment & Hobbies
        NamedIcon("palette", "Sanat & Hobi", "hobi resim tuval resim", Icons.Outlined.Palette),
        NamedIcon("sports_esports", "Oyun & Oyun Konsolu", "oyun konsol steam gaming", Icons.Outlined.SportsEsports),
        NamedIcon("movie", "Sinema & Film", "sinema film tiyatro dizi", Icons.Outlined.Movie),
        NamedIcon("gamepad", "Oyun Kolu", "gamepad konsol pc oyun", Icons.Outlined.Gamepad),
        NamedIcon("music_note", "Müzik & Enstrüman", "muzik nota sarkı konser", Icons.Outlined.MusicNote),
        NamedIcon("theater_comedy", "Tiyatro & Etkinlik", "tiyatro gosteri sahne", Icons.Outlined.TheaterComedy),
        NamedIcon("brush", "Fırça & Çizim", "firca cizim boya", Icons.Outlined.Brush),
        NamedIcon("sports_soccer", "Futbol", "futbol mac saha bilet", Icons.Outlined.SportsSoccer),
        NamedIcon("sports_basketball", "Basketbol", "basketbol pota mac", Icons.Outlined.SportsBasketball),
        NamedIcon("sports_tennis", "Tenis", "tenis raket kort", Icons.Outlined.SportsTennis),
        NamedIcon("pool", "Yüzme & Havuz", "havuz deniz yuzme spor", Icons.Outlined.Pool),
        NamedIcon("hiking", "Doğa Yürüyüşü / Kamp", "doğa kamp cadir yürüyüş", Icons.Outlined.Hiking),
        NamedIcon("self_improvement", "Yoga & Meditasyon", "yoga meditasyon zihin", Icons.Outlined.SelfImprovement),

        // Income & Work & Finance
        NamedIcon("account_balance_wallet", "Cüzdan & Harçlık", "cuzdan harclik nakit para", Icons.Outlined.AccountBalanceWallet),
        NamedIcon("work", "Part-Time & İş", "is maas part time kazanc", Icons.Outlined.Work),
        NamedIcon("laptop", "Serbest İş & Freelance", "freelance yazilim kod serbest", Icons.Outlined.Laptop),
        NamedIcon("family_restroom", "Aile Desteği", "aile anne baba destek", Icons.Outlined.FamilyRestroom),
        NamedIcon("card_giftcard", "Hediye & Bahşiş", "hediye surpriz kart bahsis", Icons.Outlined.CardGiftcard),
        NamedIcon("replay", "Geri Ödeme & İade", "iade geri odeme degisim", Icons.Outlined.Replay),
        NamedIcon("sell", "Satış & İkinci El", "satis ikinci el letgo dolap", Icons.Outlined.Sell),
        NamedIcon("attach_money", "Para & Gelir", "para gelir tl dolar nakit", Icons.Outlined.AttachMoney),
        NamedIcon("account_balance", "Banka & Hesap", "banka eft havale birikim", Icons.Outlined.AccountBalance),
        NamedIcon("credit_card", "Kredi Kartı", "kart borc ekstre hesap", Icons.Outlined.CreditCard),
        NamedIcon("payments", "Ödeme", "odeme nakit odeme nakit", Icons.Outlined.Payments),
        NamedIcon("paid", "Nakit Para", "bozuk para madeni para nakit", Icons.Outlined.Paid),
        NamedIcon("savings", "Birikim & Kumbara", "kumbara birikim tasarruf hedef", Icons.Outlined.Savings),
        NamedIcon("trending_up", "Gelir Artışı", "artis gelir kar kazan", Icons.Outlined.TrendingUp),
        NamedIcon("trending_down", "Gider Düşüşü", "dusus indirim tasarruf", Icons.Outlined.TrendingDown),

        // General / Other
        NamedIcon("category", "Genel Kategori", "diger genel kisa", Icons.Outlined.Category),
        NamedIcon("volunteer_activism", "Bağış & Yardım", "bagis yardim yardimlasma vakif", Icons.Outlined.VolunteerActivism),
        NamedIcon("pets", "Evcil Hayvan", "kedi kopek mama veteriner", Icons.Outlined.Pets),
        NamedIcon("celebration", "Kutlama & Parti", "parti dogum gunu tebrik", Icons.Outlined.Celebration),
        NamedIcon("cake", "Doğum Günü / Pasta", "pasta kek kutlama tebrik", Icons.Outlined.Cake),
        NamedIcon("child_care", "Çocuk Bakımı", "cocuk bebek kres bakim", Icons.Outlined.ChildCare),
        NamedIcon("build", "Tamir & Bakım", "tamir usta alet anahtar", Icons.Outlined.Build),
        NamedIcon("handyman", "El Aletleri", "tamirat anahtar ingiliz", Icons.Outlined.Handyman),
        NamedIcon("cloud", "Bulut & Depolama", "bulut cloud drive icloud", Icons.Outlined.Cloud),
        NamedIcon("lock", "Güvenlik & Kilit", "kilit sifre pin guvenlik", Icons.Outlined.Lock),
        NamedIcon("star", "Favori & Yıldız", "favori yildiz odul ozel", Icons.Outlined.Star),
        NamedIcon("favorite", "Sevgi & Kalp", "kalp sevgi hediye yardim", Icons.Outlined.Favorite),
        NamedIcon("thumb_up", "Beğeni", "begeni onay tamam iyi", Icons.Outlined.ThumbUp),
        NamedIcon("emoji_events", "Ödül & Kupa", "kupa birincilik basari odul", Icons.Outlined.EmojiEvents),
        NamedIcon("workspace_premium", "Premium & Madalya", "madalya rozet rozet", Icons.Outlined.WorkspacePremium),
        NamedIcon("help_outline", "Yardım & Destek", "yardim soru destek bilgi", Icons.Outlined.HelpOutline),
        NamedIcon("info", "Bilgi", "bilgi detay aciklama", Icons.Outlined.Info),
        NamedIcon("settings", "Ayarlar", "ayarlar yapilandirma secenek", Icons.Outlined.Settings)
    )

    fun iconFor(iconKey: String): ImageVector {
        val found = allIcons.find { it.key == iconKey } ?: allIcons.find { it.key == "category" }!!
        return found.icon
    }

    val selectableIcons: List<Pair<String, String>> = allIcons.map { it.key to it.name }
}
