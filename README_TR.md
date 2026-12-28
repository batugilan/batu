# Fransızca Günlük Kelime — Android Widget Projesi

Bu proje, yüklediğiniz 1000 kelimelik Fransızca günlük kelime dosyalarından oluşturulmuş, Android Studio'da doğrudan açılıp APK olarak derlenebilen temiz ve eksiksiz bir Android projesidir.

## Yapılan iyileştirmeler
- **Standart klasör yapısı**: Tüm dosyalar `app/src/main/...` altına yerleştirildi.
- **API seviyesi düzeltmesi**: `java.time.LocalDate` yerine `Calendar` tabanlı UTC gün hesabı kullanıldı (Android 6.0 / API 23+ cihazlarda çökmez).
- **Türkçe büyük harf düzeltmesi**: `Fiil` etiketi `Locale("tr", "TR")` ile `FİİL` olarak yazılır.
- **Sözlük düzeltmesi**: `plonger` kelimesindeki `"d dalmak"` yazım hatası `"dalmak"` olarak düzeltildi.
- **Widget içi kontroller**: Ana ekran üzerinden Önceki / Bugün / Sonraki kelimelere tek dokunuşla geçiş eklendi.
- **Hızlı sabitleme ekranı**: Uygulama açıldığında bugünün kelimesi ve tek dokunuşla "Ana Ekrana Widget Ekle" butonu gösterilir.

## Yöntem 1: Android Studio ile APK oluşturma
1. ZIP dosyasını çıkarın ve **Android Studio** ile klasörü açın.
2. Gradle eşitlemesinin tamamlanmasını bekleyin.
3. Menüden **Build > Build Bundle(s) / APK(s) > Build APK(s)** seçin.
4. Oluşan `app-debug.apk` dosyasını Android telefonunuza gönderip yükleyin.
5. Ana ekrana basılı tutup **Widget'lar > Fransızca Günlük Kelime** seçin veya uygulamayı açıp **Ana Ekrana Widget Ekle** butonuna dokunun.

## Yöntem 2: Bilgisayara Android Studio kurmadan APK alma (GitHub Actions)
1. ZIP içindeki tüm dosyaları yeni bir GitHub deposuna yükleyin (`.github/workflows/build-apk.yml` dahil).
2. GitHub'da **Actions** sekmesine girin.
3. Tamamlanan **Build Android APK** çalışmasını açın ve **Artifacts > fransizca-gunluk-widget-debug-apk** dosyasını indirin.

