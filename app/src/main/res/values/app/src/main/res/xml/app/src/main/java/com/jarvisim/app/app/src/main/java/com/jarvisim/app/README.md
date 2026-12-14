
# Jarvisim

Türkçe Android yapay zeka asistanı.

## Özellikler

- OpenRouter API bağlantısı
- Ücretsiz model desteği
- Türkçe komut analizi
- Android Accessibility Service
- Ekrandaki erişilebilir metinleri okuma
- Uygulama açma
- Ekrandaki metinlere göre buton tıklama
- Metin alanlarına yazı yazma
- Ekran kaydırma
- Geri ve ana ekran işlemleri
- Başlat ve durdur sistemi
- Hassas komutlar için onay

## Teknolojiler

- Kotlin
- Android SDK
- Gradle
- GitHub Actions
- OpenRouter API

## APK oluşturma

GitHub Actions sekmesinden Jarvisim APK Builder
iş akışını çalıştır.

Derleme tamamlanınca Jarvisim-APK
artifact dosyasını indir.

## Güvenlik

API anahtarı kullanıcı tarafından uygulamada girilir.
Anahtar kaynak koduna eklenmez.

Ekran erişimi kullanıcının Android ayarlarından
verdiği erişilebilirlik iznine bağlıdır.

Dosya silme ve gönderme işlemleri bu ilk sürümde
otomatik olarak gerçekleştirilmez.
