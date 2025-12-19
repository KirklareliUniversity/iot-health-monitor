# IoT Sağlık Monitörü (IoT Health Monitor)

## Proje Konusu
Hastalardan alınan hayati verileri (Kalp Atış Hızı, Vücut Sıcaklığı, SpO2) simüle eden ve bu verileri web tabanlı bir panoda anlık olarak görselleştiren bir sistem. Bu proje, herhangi bir harici framework (Spring Boot vb.) kullanmadan Saf Java (Pure Java) ile geliştirilmiştir ve nesne tabanlı programlama prensiplerini temel alarak IoT veri akışını modeller.

## Kurulum Kılavuzu

### Gereksinimler
- JDK 17 veya üzeri
- Herhangi bir Java IDE (VS Code, IntelliJ IDEA veya Eclipse)
- Modern bir Web Tarayıcısı (Chrome, Edge, Firefox)

### Kurulum Adımları
1. Proje dosyasını bilgisayarınıza indirin veya kopyalayın.
2. Bilgisayarınızda Java 17 (JDK) kurulu olduğundan emin olun.
   - Terminalde `java -version` komutu ile kontrol edebilirsiniz.
3. Proje klasörü içerisindeki `run.bat` dosyası kurulum ve başlatma işlemini otomatik yapacaktır.

### Projeyi Çalıştırma
1. Proje ana dizinindeki `run.bat` dosyasına çift tıklayın veya terminalden çalıştırın:
   ```powershell
   .\run.bat
   ```
2. Komut dosyası önce kaynak kodları derleyecek (`Compiling...`), ardından sunucuyu başlatacaktır.
3. "Starting Server..." mesajını gördüğünüzde tarayıcınızı açın.
4. Adres çubuğuna **http://localhost:8080/index.html** yazarak panele erişin.

### Olası Sorunlar ve Çözümleri
- **'javac' bulunamadı hatası**: JDK kurulu değildir veya PATH ayarları yapılmamıştır. `winget install Microsoft.OpenJDK.17` komutu ile yükleme yapabilirsiniz.
- **Port 8080 Hatası**: Başka bir uygulama 8080 portunu kullanıyorsa `SimpleHttpServer.java` dosyasından port numarasını değiştirin.
- **Türkçe Karakter Sorunu**: Dosyaların UTF-8 formatında kaydedildiğinden emin olun.

## Projenin Yapısı
Proje, Backend (Java) ve Frontend (HTML/JS/CSS) olmak üzere iki ana bölümden oluşur:

```
├── bin/               # Derlenmiş .class dosyaları (run.bat ile oluşur)
├── src/
│   ├── com/iot/       # Java Backend Sınıfları
│   │   ├── HealthData.java        # Veri model sınıfı
│   │   ├── SimpleHttpServer.java  # HTTP Sunucusu
│   │   └── SimulatorService.java  # Simülasyon Servisi
│   ├── index.html     # Web Arayüzü (Dashboard)
│   ├── style.css      # Tasarım ve Grafikler
│   └── app.js         # Frontend Mantığı ve Grafik Çizimi
└── run.bat            # Otomatik Derleme ve Çalıştırma Aracı
```

## Teknik Detaylar

### Kullanılan Veritabanı Türü
- **Bellek İçi (In-Memory)**: Bu projede harici bir veritabanı (MySQL, SQLite vb.) kullanılmamıştır. 
- Veriler anlık olarak `SimulatorService` tarafından üretilir ve canlı olarak tüketilir.
- Geçmişe dönük veriler Frontend tarafında (JavaScript) geçici bir dizide tutularak grafik oluşturulur.

### Kullanılan Geliştirme Ortamı
- **Backend**: Pure Java (Standart Kütüphaneler: `java.net`, `java.io`, `java.util`)
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (Canvas API)
- **IDE**: VS Code (veya IntelliJ IDEA uyumlu)

### Mimari

#### İstemci-Sunucu Mimarisi:
- **Backend**: HTTP Server, `/api/data` endpoint'i üzerinden JSON formatında veri sunar.
- **Frontend**: JavaScript `fetch` API kullanarak her 2 saniyede bir sunucudan güncel veriyi çeker.

#### Nesne Yönelimli Tasarım:
- `HealthData` sınıfı verileri kapsüller (Encapsulation).
- `SimulatorService`, veri üretim iş mantığını yönetir (Separation of Concerns).

## Değişkenler - Koşullar - Döngüler
- **Değişkenler**: `HealthData` sınıfında `heartRate` (int), `temperature` (double) gibi `private` değişkenler kullanılmıştır.
- **Koşullar**: Frontend tarafında ateş 37.5 derecenin üzerindeyse "YÜKSEK ATEŞ" uyarısı vermek için `if-else` yapıları kullanılmıştır. Backend'de simülasyon sınırlarını belirlemek için koşullar vardır.
- **Döngüler**: JavaScript'te grafik çizimi için geçmiş veriler üzerinde `for` döngüsü kullanılmıştır. Java'da sunucu `while(true)` döngüsü ile sürekli istekleri dinler.

## Projenin Özellikleri
- Gerçek zamanlı veri simülasyonu
- EKG benzeri dinamik kalp atış grafiği
- Görsel ve metinsel durum uyarıları (Normal/Yüksek Ateş)
- RESTful JSON API yapısı
- Karanlık mod (Dark Mode) tasarımı

## Geliştirmek İçin Neler Yapılabilir?
1. **Veritabanı Entegrasyonu**:
   - SQLite veya MySQL eklenerek hasta verileri kalıcı hale getirilebilir ve geçmişe dönük raporlama yapılabilir.
2. **Kullanıcı Girişi (Auth)**:
   - Doktorlar ve hastalar için ayrı giriş ekranları yapılabilir.
3. **Fiziksel Sensör Bağlantısı**:
   - Arduino veya Raspberry Pi üzerinden gerçek sensör verileri okunup sisteme entegre edilebilir.
4. **Çoklu Hasta Takibi**:
   - Arayüzde birden fazla hastanın verisini aynı anda gösterecek grid yapısı kurulabilir.

## Olumlu Yönler
- Harici bağımlılık (library/framework) gerektirmez, çok hafiftir.
- Kurulumu ve çalıştırması çok basittir.
- Temel HTTP ve API mantığını anlamak için eğitici bir yapıdadır.
- Görsel olarak zengin ve anlaşılır bir arayüz sunar.

## Olumsuz Yönler
- Sunucu kapatıldığında veriler kaybolur (In-Memory).
- Tek thread üzerinde çalıştığı için çok yüksek trafikli durumlarda yetersiz kalabilir.
- Güvenlik katmanı (SSL, Token) henüz eklenmemiştir.

## Bu Projeyle Neler Yapılabilir?
- Hastane yoğun bakım izleme simülasyonları.
- Giyilebilir teknoloji (akıllı saat) arayüz prototipleri.
- Tıp öğrencileri için hasta durumu senaryo eğitimleri.
- IoT veri işleme ve görselleştirme dersleri için örnek uygulama.

## Hazırlayanlar
- Muhammed Furkan ERTÜRK
- Yusuf GÜLER
- Arda ECE

---
*Bu proje eğitim amaçlı geliştirilmiştir.*
*Bu proje, Nesne Tabanlı Programlama dersi kapsamında geliştirilmiştir.*
