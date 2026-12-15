package com.ogrencitasarruf.app.domain.model

data class ReleaseChangelog(
    val versionCode: Int,
    val versionName: String,
    val releaseDate: String,
    val items: List<String>
)

object ChangelogProvider {
    val changelogs: List<ReleaseChangelog> = listOf(
        ReleaseChangelog(
            versionCode = 8,
            versionName = "2.0.0",
            releaseDate = "15 Aralık 2026",
            items = listOf(
                "Defter adı, para birimi sembolü (₺, TL, €️, $), tutarları gizleme (••••) ve binlik ayırıcı seçenekleri eklendi.",
                "Özel vurgu rengi (24 palet seçeneği), kart köşe stili (Keskin, Standart, Yumuşak) ve tam siyah AMOLED tema eklendi.",
                "Ana ekran kart sıralaması, haftanın ilk günü (Pazartesi/Pazar) ve mini takvimde hafta numaraları özelleştirmeleri eklendi.",
                "Varsayılan işlem türü, varsayılan kategori, ilk açılış ekranı ve varsayılan grafik dönemi ayarları getirildi.",
                "Tüm kişiselleştirme ayarları tamamen çevrimdışı ve geriye uyumlu olarak yerel DataStore'a entegre edildi."
            )
        ),
        ReleaseChangelog(
            versionCode = 7,
            versionName = "1.6.0",
            releaseDate = "15 Aralık 2026",
            items = listOf(
                "Güncelleme kontrolü artık her açılışta yapılıyor; 24 saatlik bekleme kaldırıldı.",
                "Yeni sürüm varsa 'Güncelleyin' uyarısı ve sürüm notlarını görüntüleme seçeneği eklendi.",
                "Güncelleme sonrasında indirilen eski APK dosyaları otomatik olarak temizleniyor.",
                "Sade 'Defter' görünümü, Material 3 teması ve çevrimdışı çalışma korundu."
            )
        ),
        ReleaseChangelog(
            versionCode = 6,
            versionName = "1.5.0",
            releaseDate = "14 Mart 2026",
            items = listOf(
                "Material 3 renk rolleri, tipografi ve shape sistemi eksiksiz tamamlandı.",
                "Form, buton, diyalog, switch ve kart bileşenleri Material 3 standartlarına tam uyumlu hale getirildi.",
                "Erişilebilirlik, odak durumları ve tıklama geri bildirimleri (state layers) iyileştirildi.",
                "Sade 'Defter' görünümü ve kişiselleştirme seçenekleri korundu."
            )
        ),
        ReleaseChangelog(
            versionCode = 5,
            versionName = "1.4.0",
            releaseDate = "14 Mart 2026",
            items = listOf(
                "PIN kilidine ek olarak 3x3 Desen (Pattern) ve Yazılı Şifre kilit yöntemleri eklendi.",
                "Şifremi unuttum / Kurtarma akışı zorunlu güvenlik sorusu ve şifrelenmiş cevap doğrulamasıyla güvenceye alındı.",
                "Biyometrik kilit açma desteği yeni kilit yöntemleriyle tam uyumlu hale getirildi.",
                "Eski PIN kilidi kullanıcıları için geriye dönük tam uyumlu geçiş ve güvenlik sorusu uyarı mekanizması kuruldu."
            )
        ),
        ReleaseChangelog(
            versionCode = 4,
            versionName = "1.3.0",
            releaseDate = "14 Mart 2026",
            items = listOf(
                "GitHub Releases entegrasyonu ile kullanıcı isteğine bağlı el ile sürüm güncelleme kontrolü eklendi.",
                "Yeni sürümlerde ilk açılışta karşılayan 'Sürüm Notları / Neler Yeni?' ekranı eklendi.",
                "İstenildiği zaman sürüm geçmişini incelemek için Ayarlar ve Hakkında ekranına 'Sürüm Notları' girişi eklendi.",
                "GitHub Actions otomatik derleme ve release yayınlama workflow akışı kuruldu."
            )
        ),
        ReleaseChangelog(
            versionCode = 3,
            versionName = "1.2.0",
            releaseDate = "14 Mart 2026",
            items = listOf(
                "Genişletilmiş kategori seçenekleri (21 gider, 9 gelir kategorisi).",
                "İşlem ekleme ekranından doğrudan yeni kategori ekleme erişimi.",
                "24 adlandırılmış renk paleti ve 100+ simge içeren aranabilir simge seçici.",
                "Form zorunluluk doğrulamaları ve anlaşılır Türkçe hata uyarıları.",
                "Uygulama içi Türkçe mini takvim bileşeni.",
                "Sanal birikim simülatörü kaldırıldı.",
                "Öğren bölümüne 25 adet yeni faydalı finansal tavsiye kartı eklendi."
            )
        ),
        ReleaseChangelog(
            versionCode = 2,
            versionName = "1.1.0",
            releaseDate = "10 Mart 2026",
            items = listOf(
                "Kişiselleştirme seçenekleri ve görünüm ayarları.",
                "Tarih seçimi ve takvim yönetim iyileştirmeleri.",
                "Üst başlık kayma hatası düzeltildi.",
                "Hızlı harcama/gelir ekleme akışı yenilendi.",
                "Hakkında ekranı ve geliştirici bilgileri.",
                "Haftalık/aylık harcama analiz grafikleri."
            )
        ),
        ReleaseChangelog(
            versionCode = 1,
            versionName = "1.0.0",
            releaseDate = "1 Mart 2026",
            items = listOf(
                "İlk sürüm; harçlık, gelir ve gider takibi.",
                "Varsayılan harcama ve gelir kategorileri.",
                "Finansal analizler ve özet bakiye takibi.",
                "Birikim hedefleri yönetimi.",
                "Öğren finansal bilgilendirme kartları.",
                "Çevrimdışı yerel veri kayıt altyapısı."
            )
        )
    )
}
