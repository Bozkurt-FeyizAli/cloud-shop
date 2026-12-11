# Sunum ve video notları

Bu dosya video (en fazla 10 dk) ve README için **toplanması gereken her şeyi** tutar.
İş ilerledikçe doldur: her adımda "📸 Kanıt" maddelerini o an çek, sonradan tekrar kurmak zor.

Ekran görüntüleri: `docs/img/` (repoya girer; içinde **şifre, anahtar, connection string,
kişisel e-posta görünmediğinden emin ol**).

---

## 1. Videonun akışı (ödevin önerdiği süreler)

### 0:00–1:00 — Fikir ve mimari (1 dk)
- Ne: "Cloud Shop" — küçük bir e-ticaret sitesi. Kategoriler, ürünler, sepet, sipariş;
  admin ürün/kategori ekler ve ürün resmi yükler.
- Neden bu uygulama: 2. sınıfta yazdığım Angular + Spring Boot + MySQL projesini temel aldım,
  bulut ödevine göre sadeleştirdim (bkz. §4 "Neyi neden çıkardım").
- Mimari çizimi göster (README'deki diyagram). Tek cümleyle her bulutun rolü:
  - **Azure:** arayüz, API, veritabanı, sırlar, giriş (Entra ID).
  - **AWS:** ürün resimleri (private S3) ve resim yüklenince çalışan Lambda (küçük resim üretir).
  - **Google:** sadece GA4 analitik.

### 1:00–5:00 — Çalışan uygulama (4 dk)
Sırayla göster (önceden prova et, ürün/kategori hazır olsun):
1. Siteyi aç → **"Giriş yap"** → Microsoft giriş ekranı (Entra ID) → geri dönüş, sağ üstte ad.
2. Kategori → ürün → **sepete ekle** → sepet → adres yaz → **sipariş ver** → "Siparişlerim"de gör
   (veritabanını kullanan özellik).
3. Admin hesabıyla: yeni ürün ekle → **resim yükle** → birkaç saniye sonra küçük resim görünür
   (S3'e yükleme → Lambda tetiklendi). AWS konsolunda Lambda'nın CloudWatch logunu göster
   (`thumbnail_created` satırı: kaynak ve küçük resim anahtarı, boyutlar).
   İsteğe bağlı 20 sn: Azure'da API logunda `Entra token for AWS: iss=… aud=… ver=1.0` satırı →
   "API AWS'ye bu token ile kimlik gösterdi, anahtar yok". DevTools → Network'te yükleme isteğinin
   `amazonaws.com`'a gittiğini göster (dosya Azure'dan geçmiyor).
4. **GA4 → Reports → Realtime overview** → aşağıdaki "Event count by Event name" kartı:
   `add_to_cart` (2. adımda), `upload_product_image` (3. adımda), `purchase_complete`.
   Demo tarayıcısında reklam engelleyici KAPALI olsun. Kod: `frontend/src/app/core/analytics.service.ts`
   + `services.ts`'teki `track(...)` çağrıları (DevTools → Network → `collect?...en=add_to_cart`).

### 5:00–9:00 — Altyapı ve süreç (4 dk)
1. `infra/azure` ve `infra/aws` klasörleri: hangi dosya ne kuruyor (kısa tur).
   Remote state nerede duruyor (Azure Storage container), neden (ekip/CI aynı state'i kullanır, kilit).
2. Bir **pull request** aç (küçük gerçek bir değişiklik: örn. Lambda `THUMB_SIZE` 320 → 400 ya da
   log saklama süresi) → Actions'ta 5 kontrol + PR'a düşen "Terraform plan" yorumu
   (`~ aws_lambda_function.thumbnail will be updated in-place`).
3. PR'ı **merge et** → `deploy`: `image` → `infra` (OIDC ile apply) → `app` (API imajı + site).
   Konuşma: "PR'da salt okunur AWS rolü, deploy'da `production` environment'ı; ikisi de anahtarsız."
   İsteğe bağlı: `production`'a required reviewer eklenirse "Review deployments → Approve" gösterilir.
4. **OIDC**: GitHub Secrets'ta kalıcı Azure/AWS anahtarı olmadığını göster; federated credential
   (Azure) ve IAM OIDC provider + role (AWS) ekranları.
5. **Key Vault**: DB şifresi burada; Container App ayarında değer değil "Key Vault referansı" var.

### 9:00–10:00 — Maliyet ve geliştirmeler (1 dk)
- Gerçek maliyet ekran görüntüsü (Azure Cost Management + AWS Billing), bütçe alarmları.
- Neyi geliştirirdim: §5'teki listeden 2–3 madde.

---

## 2. 📸 Toplanacak kanıtlar (yaptıkça işaretle)

| # | Ne | Ne zaman | Durum |
|---|---|---|---|
| 1 | Azure bütçe alarmı (5 $) ekranı | Kurulumdan **önce** | ✅ `img/azure-budget1.png`, `azure-budget2.png` (80/100 gerçekleşen + 100 tahmin) |
| 2 | AWS budget (5 $) ekranı | Kurulumdan **önce** | ✅ `img/aws-budget.png` |
| 3 | Entra app registration: expose an API (scope), app role `Admin`, kullanıcıya atama | Giriş adımı | ☐ (hazır — portal: Entra ID → App registrations → Cloud Shop; Enterprise apps → Cloud Shop → Users and groups) |
| 4 | Terraform remote state container'ı (Azure Storage) | Terraform adımı | ☐ (hazır: `stcloudshoptf03737/tfstate`, içinde azure.tfstate + aws.tfstate) |
| 5 | `terraform plan` çıktısı PR yorumunda | CI adımı | ☐ (hazır: PR #4 yorumu; videoda yeni küçük bir PR aç) |
| 6 | Başarılı deploy run'ı (Actions) | CI adımı | ☐ (hazır: deploy, PR #4 merge'ü; image → infra → app) |
| 7 | Azure federated credential + AWS OIDC role ekranı | CI adımı | ☐ (Entra → App registrations → Cloud Shop - GitHub Actions → Certificates & secrets → Federated credentials; AWS IAM → Roles → cloudshop-github-plan/deploy → Trust relationships) |
| 8 | Key Vault secrets listesi (değerler gizli) + Container App'te secret referansı + `terraform state show` çıktısında şifre yok | Sır adımı | ☐ |
| 9 | S3 bucket "Block all public access: On" | AWS adımı | ☐ (hazır: `cloudshop-images-*`; ayrıca dışarıdan erişim 403) |
| 10 | Lambda'nın S3 tetikleyicisi + CloudWatch log satırı | AWS adımı | ☐ (hazır: Lambda → Configuration → Triggers; CloudWatch'ta `thumbnail_created`) |
| 10b | IAM → Identity providers → login.microsoftonline.com/…/v2.0 ve `cloudshop-api-from-azure` rolünün trust policy'si | AWS adımı | ☐ |
| 11 | GA4 Realtime'da `add_to_cart` | GA4 adımı | ☐ (çalıştığı görüldü 11 Ara; ekran görüntüsü → `docs/img/ga4-realtime.png`) |
| 12 | Azure Cost Management ve AWS Billing gerçek maliyet | Video öncesi | ☐ → `docs/img/cost-azure.png`, `docs/img/cost-aws.png` (README bunlara bağlı) |
| 13 | `terraform destroy` sonrası boş resource group | Video sonrası | ☐ |

---

## 3. "Hangi parça hangi bulutta, neden?" (README ve konuşma için)

| Parça | Bulut / servis | Neden |
|---|---|---|
| Arayüz (Angular) | Azure Storage static website | Statik dosyalar için en ucuz yol. Static Web Apps öğrenci aboneliğinin izinli bölgelerinde yok (Azure Policy) |
| API (Spring Boot) | Azure Container Apps (Consumption) | Docker imajı çalıştırır, kimse kullanmazken **sıfıra iner**, aylık ücretsiz kota var |
| Veritabanı | Azure Database for MySQL Flexible Server (B1ms) | Eski proje MySQL; kod değişmeden taşındı. Öğrenci hesabında 12 ay ücretsiz (doğrulanacak) |
| Sırlar | Azure Key Vault | DB şifresi vb. burada; uygulama managed identity ile okur |
| Giriş | Microsoft Entra ID | Ödev şartı; backend token'ı doğrular, admin yetkisi Entra **app role** ile |
| Ürün resimleri | AWS S3 (private) | İkinci bulut; tarayıcı resmi backend'in ürettiği **süreli link** ile doğrudan yükler |
| Olayla tetiklenen fonksiyon | AWS Lambda (S3 event) | Resim gelince küçük resim üretir; HTTP değil **dosya yükleme olayı** ile çalışır |
| Analitik | Google Analytics 4 | Ödev şartı; özel olay `add_to_cart`, `purchase_complete` |
| Backend imajı | GitHub Container Registry | Ücretsiz; Azure Container Registry ayda ~5 $ tutardı |
| Altyapı kodu | Terraform (iki ayrı stack) | Her bulut kendi klasöründe, state Azure Storage'da |
| CI/CD | GitHub Actions + OIDC | Kalıcı anahtar yok; GitHub her çalışmada kısa ömürlü token alır |

**İki bulut nasıl konuşuyor?** (videoda diyagramla 30 sn)
1. Azure'daki API, **anahtarsız** olarak AWS'ye kimlik gösterir: managed identity → Entra token →
   AWS STS `AssumeRoleWithWebIdentity` → 1 saatlik geçici AWS kimliği. AWS bu güveni IAM'deki
   "Identity provider" (Entra) ve rolün trust policy'si (sadece bu kimliğin `sub`'ı) ile kurar.
2. API bu kimlikle S3 için *presigned URL* (süreli, tek dosyaya özel link) üretir.
3. Tarayıcı resmi doğrudan S3'e yükler → S3 olayı Lambda'yı tetikler → küçük resim `thumbs/`'a.
4. Ürün listesinde API yine presigned GET linkleri verir (bucket private).
Konuşma cümlesi: *"İki bulut arasında tek bir kalıcı anahtar yok; güven, kimlik federasyonuyla."*

---

## 4. Neyi neden çıkardım (sadeleştirme)

Eski proje: ~13.000 satır frontend, ~5.000 satır backend, 20+ tablo.
Ödev "uygulamanın büyüklüğü değil bulut mimarisi notlanır" dediği için:

- **Çıkanlar:** Stripe ödeme, Google ile giriş, kendi şifreli giriş sistemi (JWT + refresh token),
  satıcı paneli, şikayetler, kargo takibi, yorumlar, sözleşme/PDF, admin istatistik paneli,
  Cloudinary, sunucu tarafı render (SSR).
- **Kalanlar:** kategori, ürün, sepet, sipariş, admin ürün/kategori yönetimi.
- **Backend yeniden yazıldı** (aynı veri modeli, ~900 satır): eski kodda güvenlik hataları vardı —
  ör. "siparişlerim" herkes için 1 numaralı kullanıcının siparişini dönüyordu, sepet uçları
  URL'deki kullanıcı numarasına güveniyordu. Yeni kodda kullanıcı her zaman token'dan gelir.
- **Frontend küçültüldü:** 267 dosya / ~13.000 satır → 28 dosya / ~1.200 satır. Angular 19
  standalone; Angular Material ve Tailwind (zaten tam çalışmıyordu) yerine tek CSS dosyası.
  Giriş MSAL (Microsoft'un tarayıcı giriş kütüphanesi) ile.
- **Sayılarla:** tablo sayısı 20+ → 6 (users, categories, products, cart_items, orders, order_items).
- **Eski repo kullanılmadı, yeni repo açıldı:** eski repoda Stripe test anahtarı ve DB şifresi
  git geçmişindeydi; ödev "geçmişte bile sır olmayacak" diyor.

Kısa konuşma cümlesi: *"Var olan bir uygulamayı buluta taşırken ilk iş, gerekmeyen kısımları
atıp güvenlik açıklarını kapatmaktı; sonra bulut parçalarını ekledim."*

---

## 5. Geliştirme fikirleri (videonun son dakikası)
- Özel alan adı + Front Door/WAF (maliyet nedeniyle yapılmadı).
- Staging ortamı (ayrı Terraform workspace) ve PR başına önizleme ortamı.
- Resimler için CloudFront CDN; Lambda ile birden çok boyut.
- Container Apps'te minimum 1 replika (soğuk başlangıç gider ama ücret başlar).
- Application Insights ile izleme/alarmlar.
- Ödeme (Stripe) geri eklenebilir; anahtarı Key Vault'tan okunur.

---

## 6. Maliyet tahmini (README'ye girecek; gerçek rakamla güncelle)

| Kalem | Tahmin / ay | Not |
|---|---|---|
| Storage static website | ~0,01 $ | Birkaç MB dosya + az trafik |
| Container Apps (consumption) | 0 $ | Ücretsiz kota: 180k vCPU-sn, 360k GiB-sn, 2M istek |
| MySQL Flexible B1ms | 0 $ (12 ay) | Ücretsiz teklif yoksa ~12–15 $/ay → **yalnızca demo günleri açık tut** |
| Key Vault | ~0,01 $ | İşlem başı ücret |
| Storage (tfstate) + Log Analytics | ~0,1 $ | 5 GB/ay log ücretsiz |
| AWS S3 + Lambda | 0 $ | Ücretsiz katman / kredi |
| **Toplam** | **~0–1 $** | Sınır 30 $; bütçe alarmı 5 $ |

> Doğrulanacak: Azure for Students'ta MySQL B1ms ücretsiz mi; yeni AWS hesabında S3 ücretsiz
> katmanı nasıl (2025 sonrası AWS "free plan" kredi sistemi).

---

## 7. Sık sorulabilecek sorular (hazırlık)
- *Neden Polonya?* Öğrenci aboneliği sadece 5 Avrupa bölgesine izin veriyor (Azure Policy);
  MySQL'in küçük (B1ms) sürümü bunlardan sadece Polonya ve İspanya'da var. Videoda policy ekranı
  gösterilebilir — "bulut kısıtlarına göre mimari kararı" iyi bir konuşma noktası.
- *State neden Azure'da, AWS stack'ininki bile?* Tek yerde, tek erişim modeli (Entra + RBAC),
  blob lease ile kilit; CI zaten iki buluta da OIDC ile giriyor.
- *Token'ı backend nasıl doğruluyor?* Entra'nın public key'leri (JWKS) ile imza; ayrıca issuer,
  audience (bizim API'nin client id'si) ve süre kontrolü. Spring Security resource server.
- *Admin kim?* Entra app role `Admin` atanan kullanıcı; token'da `roles` claim'i gelir.
- *DB şifresi nerede?* Terraform apply sırasında rastgele üretir → MySQL'e ve Key Vault'a gönderir →
  Container App onu managed identity ile **Key Vault referansı** olarak okur. Kodda, repoda,
  app ayarlarında düz metin olarak yok.
- *Terraform state'te şifre olmuyor mu?* **Olmuyor.** Şifre `ephemeral` kaynakla üretilip sadece
  write-only alanlara (`administrator_password_wo`, `value_wo`) gidiyor; state ve plan'da hiç yer
  almıyor. (Videoda: `terraform state show` çıktısında şifre alanının boş olduğunu göster.)
  State yine de private, Entra korumalı bir Storage'da.
- *Neden Container Apps, App Service değil?* Sıfıra inebiliyor; App Service ücretsiz planda Java
  container için yetersiz/her zaman açık.
- *Soğuk başlangıç?* İlk istek 20–40 sn sürebilir (Java + sıfırdan kalkış). Demo öncesi bir kez
  çağırıp ısıtırım.

## 7b. Entra akışı (videoda anlatmak için, 30 sn)
1. Kullanıcı "Giriş yap" → MSAL Microsoft'a yönlendirir (authorization code + PKCE).
2. Dönüşte tarayıcı bir **access token** alır: audience = bizim client id, `roles` içinde `Admin`.
3. Her API isteğinde `Authorization: Bearer <token>`.
4. Spring Security token'ı Entra'nın public key'leriyle doğrular (imza, issuer, audience, süre);
   `roles` → `ROLE_Admin`. Kullanıcı tablosuna `oid` ile kaydedilir — şifre bizde hiç yok.
5. Gösterim: tarayıcı DevTools → Network → bir istekteki Bearer token'ı jwt.ms'de aç (roles, aud, iss).

## 7c. Adresler (demo öncesi kontrol et; destroy/apply sonrası değişebilir)
- Site: `terraform -chdir=infra/azure output -raw web_url`
- API: `terraform -chdir=infra/azure output -raw api_url` (+ `/api/health`)
- Demo öncesi API'yi ısıt: `curl <api_url>/api/health` (soğuk başlangıç ~20 sn)

## 8. Yolda karşılaşılan sorunlar (videoda 1 dk'lık "öğrendiklerim" için iyi malzeme)
- Öğrenci aboneliği sadece 5 bölgeye izin veriyor → Static Web Apps yok, MySQL sadece Polonya/İspanya.
- Container Apps ortamı varsayılan "Express" modda açıldı, Key Vault referanslarını reddetti →
  ortam modunu azapi ile açıkça seçtim (Terraform'da provider eksikliğini başka provider ile kapatma).
- Bölge başına tek ortam kotası → deneme ortamlarının silinmesini beklemek gerekti.
- İlk girişte paralel istekler aynı kullanıcıyı iki kez eklemeye çalıştı (500) → testle yeniden
  üretildi, ayrı kısa transaction + çakışmada okuma ile düzeltildi.
- Azure → AWS federasyonu ilk denemede reddedildi ("could not be validated"). Hata mesajlarını
  ayırt ederek (issuer bulunamadı / audience yanlış / imza doğrulanamadı) sorunu daralttım;
  sertifika zincirlerini inceledim, sonra Entra'nın AWS'nin iyi desteklediği v1 token desenine geçtim.
- CI'ın ilk çalışmasında AWS rolüne giriş reddedildi. CloudTrail'deki reddedilen
  AssumeRoleWithWebIdentity kaydında GitHub token'ının `sub` değeri göründü: GitHub bu repo için
  kullanıcı/repo ID'li (değiştirilemez) biçimi kullanıyor. Güven kuralları buna göre düzeltildi.
