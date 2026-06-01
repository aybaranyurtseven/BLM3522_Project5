# Akıllı Şehir Trafik Monitörü (Smart City Traffic Monitor)

Bu proje, bir "Akıllı Şehir" konsepti altında sensörlerden gelen trafik yoğunluğu verilerini **gerçek zamanlı (real-time)** olarak toplayıp görselleştiren bir bulut mimarisi uygulamasıdır.

## 🏗️ Mimari ve Veri Akışı

Proje uçtan uca şu şekilde çalışır:
1. **IoT Simülatörü (Python):** Şehrin farklı bölgelerindeki araç sayısı ve ortalama hız verilerini rastgele üretir ve **MQTT** protokolü üzerinden AWS IoT Core'a gönderir.
2. **AWS IoT Core & SQS:** AWS IoT Core, kendisine gelen bu veriyi yakalar ve bir "IoT Rule" (Kural) sayesinde **AWS SQS** (Mesaj Kuyruğu) servisine aktarır.
3. **Backend (Spring Boot):** Spring Cloud AWS SQS Listener kullanarak kuyruktaki (SQS) mesajları dinler ve okur. Veriyi işleyip veritabanına (H2 in-memory) kaydeder.
4. **Gerçek Zamanlı İletişim (WebSocket):** Backend, işlediği yeni veriyi Spring WebSocket aracılığıyla anında frontend'e yayınlar (broadcast).
5. **Frontend (Thymeleaf + Chart.js):** Saniye saniye gelen veriyi yakalar, arayüzdeki grafikleri ve son gelenler tablosunu sayfa yenilemesine gerek kalmadan günceller.

## 🛠️ Kullanılan Teknolojiler
* **Bulut:** AWS IoT Core, AWS SQS, MQTT Protokolü
* **Backend:** Java 23, Spring Boot 3.3, Spring Data JPA, Spring WebSocket
* **Frontend:** HTML5, Bootstrap 5, Thymeleaf, Chart.js, SockJS, STOMP.js
* **Veritabanı:** H2 In-Memory Database (Yerel kurulum gerektirmez)
* **IoT Script:** Python 3.13, paho-mqtt (v2+)

## 🚀 Nasıl Çalıştırılır?

### 1. AWS Ayarları (Ön Koşul)
Kendi AWS hesabınızda bir **IoT Thing** ve **SQS Kuyruğu** oluşturmuş olmanız gerekmektedir. Cihaz sertifikalarını `simulator/certs/` klasörüne eklemelisiniz.
`smart-city/src/main/resources/application.properties` dosyasına AWS erişim anahtarlarınızı (Access & Secret Key) girmelisiniz.

### 2. Spring Boot Sunucusunu Başlatma
Terminali açın ve projenin Java dizinine giderek çalıştırın:
```bash
cd smart-city
mvn spring-boot:run
```
Uygulama başarıyla başladığında tarayıcınızdan **`http://localhost:8085`** adresine gidebilirsiniz.

### 3. IoT Simülatörünü Başlatma
Yeni bir terminal penceresi açın, Python bağımlılıklarının kurulu olduğundan emin olun ve betiği çalıştırın:
```bash
cd simulator
pip install paho-mqtt
python traffic_simulator.py
```

Uygulamanın arayüzünde verilerin saniyeler içinde canlı olarak aktığını göreceksiniz.
