import time
import json
import random
import paho.mqtt.client as mqtt
from datetime import datetime
import os

# AWS IoT Core Konfigürasyonu (Bu alanlar AWS üzerinden alınacak sertifikalarla doldurulmalı)
AWS_IOT_ENDPOINT = "a9z1wmqzgh65t-ats.iot.us-east-1.amazonaws.com"
CLIENT_ID = "TrafficSimulator"
TOPIC = "smartcity/traffic"

# Sertifika yolları (certs klasörü içine atılmalı)
CERT_DIR = "certs"
CA_PATH = os.path.join(CERT_DIR, "AmazonRootCA1.pem")
CERT_PATH = os.path.join(CERT_DIR, "certificate.pem.crt")
KEY_PATH = os.path.join(CERT_DIR, "private.pem.key")

def on_connect(client, userdata, flags, rc):
    if rc == 0:
        print("AWS IoT Core'a başarıyla bağlanıldı.")
    else:
        print(f"Bağlantı hatası, Kod: {rc}")

# MQTT İstemcisini Hazırla
client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION1, CLIENT_ID)
client.on_connect = on_connect

# Eğer sertifikalar varsa AWS'ye bağlanmayı dener, yoksa sadece konsola yazar
USE_AWS = os.path.exists(CA_PATH) and os.path.exists(CERT_PATH) and os.path.exists(KEY_PATH)

if USE_AWS:
    print("Sertifikalar bulundu, AWS IoT Core'a bağlanılıyor...")
    client.tls_set(ca_certs=CA_PATH, certfile=CERT_PATH, keyfile=KEY_PATH)
    client.connect(AWS_IOT_ENDPOINT, 8883, 60)
    client.loop_start()
else:
    print("UYARI: 'certs' klasöründe AWS sertifikaları bulunamadı!")
    print("Sadece simülasyon verisi konsola yazdırılacak.")
    print("Lütfen AWS IoT Core üzerinden oluşturduğunuz sertifikaları 'certs' klasörüne ekleyin ve Endpoint'i güncelleyin.\n")

regions = ["Kadikoy", "Besiktas", "Sisli", "Uskudar", "Atasehir", "Levent"]

def simulate_traffic():
    while True:
        data = {
            "region": random.choice(regions),
            "vehicle_count": random.randint(10, 500),
            "average_speed": random.randint(5, 80), # km/h
            "timestamp": datetime.now().isoformat()
        }
        
        payload = json.dumps(data)
        print(f"[{datetime.now().strftime('%H:%M:%S')}] Üretilen Veri: {payload}")
        
        if USE_AWS:
            client.publish(TOPIC, payload, qos=1)
            print(" -> AWS IoT Core'a gönderildi.")
            
        time.sleep(5) # 5 saniyede bir veri üretir

if __name__ == "__main__":
    print("--- Akıllı Şehir: Trafik Yoğunluğu Simülatörü ---")
    try:
        simulate_traffic()
    except KeyboardInterrupt:
        print("Simülatör durduruldu.")
        if USE_AWS:
            client.loop_stop()
            client.disconnect()
