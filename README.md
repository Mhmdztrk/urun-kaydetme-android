# Ürün Kaydetme (urunkaydetme)

Android uygulaması: ürün kaydı, güncelleme ve detay akışları; Firebase Realtime Database ve Firebase Storage kullanır. Barkod (ZXing) ve kamera izinleri içerir.

## Gereksinimler

- [Android Studio](https://developer.android.com/studio) (önerilen: Hedgehog veya üzeri)
- JDK 8+
- Android SDK 34 (projede `compileSdk` / `targetSdk`)

## Yerelde çalıştırma

1. Depoyu klonlayın.
2. Kökte `local.properties` oluşturun (Android Studio genelde otomatik ekler):

   ```properties
   sdk.dir=C\:\\Users\\SIZ\\AppData\\Local\\Android\\Sdk
   ```

   Yolu kendi SDK kurulumunuza göre düzenleyin.

3. `app/google-services.json` dosyası repoda bulunur. Kendi Firebase projenizi kullanacaksanız [Firebase Console](https://console.firebase.google.com) üzerinden Android uygulaması ekleyip indirdiğiniz dosyayla değiştirin.

4. Derleme:

   ```bash
   .\gradlew.bat assembleDebug
   ```

   (Linux/macOS: `./gradlew assembleDebug`)

## Firebase ve güvenlik (public repo)

`google-services.json` istemci yapılandırması içerir; güvenlik **Firebase kuralları** ve konsol ayarlarıyla sağlanır.

- **Realtime Database** ve **Cloud Storage** kurallarını mutlaka gözden geçirin; herkese açık okuma/yazma (`read, write: if true` vb.) production’da kullanmayın.
- İhtiyaca göre [App Check](https://firebase.google.com/docs/app-check) ve API kısıtlamalarını değerlendirin.

## GitHub’a public repository olarak yükleme

1. [GitHub](https://github.com/new) üzerinde **New repository** oluşturun: **Public**, boş repo (README eklemeden) önerilir; böylece mevcut `main` geçmişiyle çakışma olmaz.
2. Yerelde (bir kez):

   ```bash
   git remote add origin https://github.com/KULLANICI_ADINIZ/REPO_ADI.git
   git push -u origin main
   ```

   SSH kullanıyorsanız:

   ```bash
   git remote add origin git@github.com:KULLANICI_ADINIZ/REPO_ADI.git
   git push -u origin main
   ```

3. GitHub kimlik doğrulaması için [HTTPS ile PAT](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/creating-a-personal-access-token) veya [SSH anahtarı](https://docs.github.com/en/authentication/connecting-to-github-with-ssh) kullanın.

## Lisans

Bu depo [MIT Lisansı](LICENSE) altındadır.
