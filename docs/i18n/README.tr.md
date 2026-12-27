# SaponiLab

**SaponiLab** (`com.northfield.saponilab`), zanaatkar sabun üreticileri ve mum yapımcıları için oluşturulmuş çevrimdışı öncelikli bir botanik eczane defteri ve hassas formülasyon hesaplayıcısıdır.

---

## Temel Özellikler

### 1. Saponifikasyon Hesaplayıcısı (Sabun)
- **NaOH, KOH ve Çift Kostik Desteği**: Sıcak ve soğuk proses partilerini mutlak kimyasal hassasiyetle formüle edin.
- **85+ Baz Yağ**: Otomatik yağ asidi profiliyle kapsamlı yağ veritabanı.
- **6 Eksenli Kalıp Kalite Radarı**: Kalıp özelliklerini anında görselleştirin (sertlik, temizleme, kondisyon, köpüklü, kremamsı, iyot indeksi).
- **Süperfat & Su İndirimleri**: Tamamen özelleştirilebilir su-yağ oranları ve süperfat yüzdeleri.

### 2. Mum Formülasyon Stüdyosu
- **Koku Yükü Hesaplaması**: Kesin balmumu-koku oranları ($W = T / (1 + f)$).
- **Çoklu Kap Ölçeklendirme**: Balmumu ve fitil ağırlıklarını birden fazla kalıp üzerinde sorunsuz bir şekilde ölçeklendirin.
- **Mum Döküm Sıcaklığı Kılavuzları**: 14+ balmumu ailesi genelinde referans veriler (soya, balmumu, parafin, Hindistan cevizi, palm).

### 3. Yerel Android Süper Güçleri
- **Kürleme Rafı Geri Sayım Widget'ı (Glance)**: Aktif sabun ve mum partileri için kürleme geri sayımlarını doğrudan ana ekranınızda izleyin.
- **Hızlı Ayarlar Kutucuğu**: Parti zamanlayıcılarını anında başlatın.
- **Uygulama Kısayolları**: Başlatıcınızdan yeni sabun veya mum formülasyonlarını hızlı bir şekilde başlatın.

### 4. İş & Dışa Aktarım Araçları
- **Parti Maliyet (COGS) Defteri**: Yağların, kostiğin, esansiyel yağların ve ambalajın birim maliyetlerini takip edin.
- **Marj Fiyatlandırması**: Önerilen kar marjları ile toptan ve perakende fiyatlandırmayı hesaplayın.
- **Dışa Aktarma**: Formülleri ve parti kayıtlarını CSV, JSON ve yazdırılabilir tezgah kartlarına aktarın.

### 5. Atelier Pro (İsteğe Bağlı Yükseltme)
- **Yapay Zeka SDS & IFRA Tarayıcı**: Koku güvenlik sayfalarını analiz etmek için Gemini 2.5 Flash tarafından desteklenmektedir.
- **Markalı Stüdyo INCI Sayfaları**: Profesyonel PDF formülasyon sayfaları oluşturun.
- **Çoklu Cihaz Senkronizasyonu**: Firebase Firestore ile güvenli bulut yedekleme.

---

## Gizlilik & Çevrimdışı Garanti
- **%100 Çevrimdışı Öncelikli**: Temel hesaplamalar ve parti defteri internet bağlantısı gerektirmez.
- **Reklamsız**: Temiz, dikkat dağıtmayan zanaatkar çalışma alanı.
- **Zorunlu Giriş Yok**: Hesap kaydı duvarları olmadan anında kullanın.

---

## Kaynaktan Derleme

```bash
# D:\App Factory\apps\saponi-lab dizininde klonlayın veya açın
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Lisans
**Apache Lisansı 2.0** altında lisanslanmıştır. **Northfield Software LTD** tarafından geliştirilmiştir.
