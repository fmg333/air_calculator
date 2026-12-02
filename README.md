# Air Calculator

ISA atmosfer + TAS/CAS/EAS/Mach dönüştürücü. Tek kaynak: `docs/index.html`.

```
docs/                  web uygulaması (GitHub Pages buradan yayınlanır)
android/               APK kabuğu: Pages sitesini açar, internet yoksa APK içindeki kopyayı gösterir
.github/workflows/     android/ değişince imzalı APK derler ve GitHub Release olarak yayınlar
```

İmza anahtarı (`aircalc.jks`) bu repoda **yok**; GitHub Secrets'ta durur (`.gitignore` engeller).

## Kurulum (bir kez)
1. **Public** repo oluştur (ücretsiz planda GitHub Pages yalnızca public repolarda çalışır).
2. Dosyaları yüklemeden önce **Settings → Secrets and variables → Actions → New repository secret**
   ile 4 secret ekle (değerler `aircalc_secrets.txt` içinde):
   `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, `KEYSTORE_BASE64`
3. Bu repodaki dosyaları klasör yapısını koruyarak yükle → ilk APK otomatik derlenir.
4. **Settings → Pages → Build and deployment**: Source = *Deploy from a branch*,
   Branch = `main`, klasör = `/docs` → **Save**.

## Linkler (paylaşılacak olanlar)
- Web / iPhone: `https://<kullanıcı-adı>.github.io/<repo-adı>/`
  (Safari → **Share → Add to Home Screen**)
- Android APK (her zaman en son sürüm):
  `https://github.com/<kullanıcı-adı>/<repo-adı>/releases/latest/download/AirCalculator.apk`

## Güncellemeler nasıl gider
- `docs/` içindeki değişiklikler (hesaplar, arayüz): commit edince 1–2 dk içinde hem web hem APK
  kullanıcılarına **otomatik** gider; APK'yı yeniden kurmak gerekmez. İnternet yokken son açılan sürüm çalışır.
- `android/` değişirse yeni APK derlenir ve Release olarak yayınlanır; eski APK'yı kullananlar
  uygulamanın üstünde "New app version available" uyarısı görür (aynı anahtarla imzalı → üzerine kurulur).
- Elle APK derletmek: **Actions → Build APK → Run workflow**.

## Report an issue
Uygulamanın altındaki **Report an issue** butonu, açıklama + mevcut girdiler + cihaz bilgisiyle:
- **GitHub**: repoda hazır doldurulmuş bir issue açar (bildireni GitHub hesabı gerekir).
  Issues varsayılan olarak açıktır (**Settings → General → Features → Issues**).
- **E-mail** (isteğe bağlı): `docs/index.html` başındaki `REPORT_EMAIL = ''` satırına adresini yaz.

## Anahtar
`aircalc.jks` ve şifresini repo dışında yedekle. Kaybolursa yeni APK eskisinin üzerine kurulamaz.
Yeni anahtar gerekirse:
```
keytool -genkeypair -keystore aircalc.jks -alias aircalc -keyalg RSA -keysize 2048 -validity 10000
[Convert]::ToBase64String([IO.File]::ReadAllBytes("aircalc.jks")) | Set-Clipboard   # PowerShell
```
ve 4 secret'ı güncelle.
