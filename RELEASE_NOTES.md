# 1.0.0-beta26

Çevrilen altyazı artık dışarıda da duruyor. Derleme, birim testleri ve Android 14 emülatöründe çeviri + kaydetme testi (11 adım, çökme yok) geçti. Gerçek telefonda denenmedi.

- **Yeni:** Çeviri bitince altyazı videonun yanına `video-adı.tr.srt` olarak kaydedilir ve yeri ekranda yazılır. Videonun yanına yazılamazsa İndirilenler/OpenPlayer klasörüne kaydedilir. Var olan dosyanın üstüne yazılmaz.
- **Yeni:** Altyazı menüsünde **Altyazıyı dışarı kaydet**: daha önce çevrilmiş, indirilmiş ya da eklenmiş, o an yüklü olan altyazıyı aynı yere kaydeder.
- Özel klasördeki (kasa) videolar için dışarı kayıt yapılmaz.

# 1.0.0-beta25

Erişilebilirlik, dışarıdan dosya açma ve belge düzeltmeleri. Derleme, 181 birim testi ve Android 14 emülatöründe 490 adımlık gezinme/oynatma testi (çökme yok) geçti. Gerçek telefonda denenmedi. Emülatör testindeki 4 işlev adımı (uzun basınca 2x, devam et sorusu, sarma düğmeleri) önceki sürümde de aynı şekilde başarısız görünüyor; bu sürümde değişmedi, ayrıca incelenecek.

- **Güncelleme hatası düzeltildi:** beta23 ve beta24 aynı iç sürüm numarasını (versionCode 23) taşıyordu, Android beta24'ü beta23'ün üstüne güncelleme olarak kurmayabilirdi. Artık numara artıyor (24).
- **Yeni:** Başka uygulamalardan ses dosyaları (audio/*), rtsp/smb/ftp adresleri ve HLS/DASH oynatma listesi adresleri OpenPlayer ile açılabilir.
- **Yeni:** Bütün simge düğmelerinde ekran okuyucu (TalkBack) açıklaması var (12 dilde; çeviriler makine çevirisi).
- **Düzeltildi:** README ve 12 dilin açıklamasında "parolalar şifresiz" yazıyordu; parolalar aslında Android Keystore ile şifreli saklanır. SECURITY.md eski motor adlarından arındırıldı.
- **Geliştirici:** Manifest sözleşmesi için birim testi, CI'da Lint raporu (yayını durdurmaz).

# 1.0.0-beta24

GitHub kullanıcı adı değişti (avsessisozx → bengutamga). Ayarlar'daki proje bağlantısı ve lisans sayfası yeni adresi gösteriyor. Oynatma tarafında değişiklik yok; beta23'teki mpv motoru aynen duruyor.

# 1.0.0-beta23

Oynatma motoru baştan değişti: video ve müzik artık **mpv** (libmpv + FFmpeg) ile çalıyor. ExoPlayer ve VLC tamamen kaldırıldı. Derleme ve birim testleri geçti; gerçek cihazda 4K akıcılığı henüz denenmedi.

- **Yeni:** ASS/SSA altyazılar tam stiliyle gösterilir (libass). Gömülü altyazı çevirisi eklendi (yalnız MKV/WebM/MP4; resim altyazılar çevrilemez). Ses ayarlarına gece modu eklendi.
- **Kaldırıldı:** "Akıcı değilse VLC'ye geç" ayarı ve VLC motoru.
- **Değişen:** ASS altyazıda boyut/renk ayarı uygulanmaz. "/" italik işareti gömülü altyazıda çalışmaz.
- **Değişen:** Ekolayzır, bas ve yankı artık yazılım filtresi; ses birebir aynı olmayabilir. Ses artırmada sınırlayıcı yok, çok yüksekte bozulabilir.
- **Değişen:** Müzikte şarkılar arası boşluksuz geçiş yok. Eklenen harici ses dosyası, yeni video açılınca düşer.
- Kaynak kodu: mpv ve FFmpeg GPL lisanslı; kaynak arşivleri bu sürümün dosyaları arasında (`OpenPlayer-native-sources.tar`).

# 1.0.0-beta22

Ağır 4K videolarda yazılım çözücü takılmasına karşı ölçüm ve otomatik geçiş eklendi. Birim testleri ve derleme CI'da geçti; gerçek cihazda (Galaxy Tab A9+) his sende.

- **Akıcı değilse VLC'ye geç** (Ayarlar → Video, varsayılan açık): yerel bir videoda yazılım (FFmpeg) çözücüsüyle kareler birkaç saniye boyunca sürekli atlanıyorsa, oynatma aynı konumdan VLC motorunda devam eder. Oynatma motoru "yalnız yerleşik" seçiliyse devreye girmez.
- **Hata raporuna "Son oynatma" bölümü:** video biçimi (çözünürlük, kodek, bit derinliği, kare hızı, bit hızı), çalışan çözücü, çizilen/atlanan kare sayıları. Takılmayı ekran görüntüsü yerine rapordan teşhis edebilmek için.
