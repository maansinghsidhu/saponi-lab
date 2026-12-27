# Gizlilik Politikası — SaponiLab

**Yürürlük Tarihi:** 27 Aralık 2026  
**Uygulama:** SaponiLab (`com.northfield.saponilab`)  
**Geliştirici:** Northfield Software LTD  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, Birleşik Krallık  
**İletişim E-postası:** maanindersinghsidhu@gmail.com

---

## 1. Çevrimdışı Öncelikli Mimari

SaponiLab, **çevrimdışı öncelikli** bir botanik sabun ve mum formülasyon defteri olarak tasarlanmıştır. Saponifikasyon kostik hesaplamaları (NaOH, KOH, hibrit çift kostik), 86 yağın yağ asidi profili, mum koku yükü ölçeklendirmesi, kürleme rafı geri sayımları, birim maliyet hesaplamaları, Glance ana ekran widget'ları, CSV/JSON yedeklemeleri ve yazdırılabilir tezgah kartları dahil olmak üzere tüm temel özellikler, internet bağlantısı veya kullanıcı hesabı gerektirmeden doğrudan Android cihazınızda yerel olarak çalışır.

## 2. Cihazınızda Yerel Olarak Saklanan Veriler

Varsayılan olarak, kaydedilmiş formülasyonlarınız, özel yağ/balmumu özellikleriniz, kürleme başlangıç tarihleriniz ve stüdyo tercihikleriniz (stüdyo marka adı, kütle/sıcaklık birimleri, para birimi simgesi ve tema ayarları), SaponiLab\'ın özel uygulama korumalı alanında yalnızca yerel Android depolama alanında (Room SQLite veritabanı ve Jetpack DataStore) saklanır.

- **Reklam SDK\'sı Yoktur:** SaponiLab, üçüncü taraf reklam ağları veya davranışsal izleyiciler içermez.
- **Veri Satışı Yoktur:** Northfield Software LTD, formülasyonlarınızı veya kişisel bilgilerinizi veri komisyoncularına asla satmaz, kiralamaz veya paylaşmaz.

## 3. İsteğe Bağlı Yapay Zeka SDS & IFRA Belge Tarayıcı (Atelier Pro)

**Atelier Pro**\'nun kilidini açarsanız ve bir tedarikçi Güvenlik Bilgi Formu (SDS), IFRA sertifikası alıntısı veya içerik faturası analiz etmeyi seçerseniz:

- **İzinsiz Fotoğraf Seçimi:** SaponiLab, sistem Android Fotoğraf Seçici\'yi (`PickVisualMedia`) kullanır, böylece uygulama fotoğraf kitaplığınıza veya kamera depolama alanınıza asla geniş erişim istemez.
- **Geçici İşleme:** Yalnızca açıkça gönderdiğiniz belirli metin alıntısı veya belge fotoğrafı, yapılandırılmış formülasyon güvenlik alanlarını (maksimum cilde uygun yük, mum yükü, parlama noktası ve birim maliyet) çıkarmak amacıyla TLS üzerinden **Firebase AI Logic (Gemini 2.5 Flash)**\'a iletilir. SaponiLab, yüklenen SDS görüntülerini harici sunucularda saklamaz.

## 4. İsteğe Bağlı Bulut Stüdyo Yedekleme & Çoklu Cihaz Senkronizasyonu (Atelier Pro)

Bulut senkronizasyonu kesinlikle **isteğe bağlıdır**:

- Android Credential Manager aracılığıyla **Google ile Giriş Yap**\'ı seçerseniz SaponiLab, yalıtılmış bir Identity Platform kiracısı (`saponi-lab-4km8q`) kullanarak **Firebase Authentication** aracılığıyla hesabınızı doğrular.
- **Buluta Yedekle**\'ye dokunduğunuzda, kaydedilen parti kayıtlarınız aktarım sırasında şifrelenir (HTTPS/TLS) ve yalıtılmış bir Cloud Firestore veritabanında (`saponi-lab`) kimliği doğrulanmış kullanıcı ID\'niz (`users/{uid}/batches`) altında saklanır.
- **Atelier Pro -> İsteğe Bağlı Bulut Stüdyo Senkronizasyonu** bölümünden istediğiniz zaman çıkış yapabilir veya bulut senkronizasyonlu kayıtların kalıcı olarak silinmesini `maanindersinghsidhu@gmail.com` adresine e-posta göndererek talep edebilirsiniz.

## 5. Google Play Faturalandırma

İsteğe Bağlı **Atelier Pro** abonelikleri ve ömür boyu kilit açma işlemleri doğrudan **Google Play Faturalandırma** tarafından gerçekleştirilir. Northfield Software LTD kredi kartı numaralarınızı, banka detaylarınızı veya ödeme kim bilgilerinizi asla almaz veya saklamaz.

## 6. Haklarınız & Veri Silme

- **Yerel Veriler:** Kaydedilmiş bireysel partileri Kürleme & Maliyet çalışma alanından silebilir veya **Android Ayarları -> Uygulamalar -> SaponiLab -> Depolama -> Verileri Temizle** (veya uygulamayı kaldırarak) yoluyla tüm yerel uygulama verilerini istediğiniz zaman silebilirsiniz.
- **Bulut Verileri & Talepler:** İsteğe bağlı bulut yedekleme verilerine erişim veya silme talebinde bulunmak ya da UK GDPR / AB GDPR / CCPA kapsamındaki her türlü gizlilik sorusu için **Northfield Software LTD** ile `maanindersinghsidhu@gmail.com` adresinden iletişime geçin.
