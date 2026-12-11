# İş planı ve durum

Tek kişilik proje. Her adım bitince işaretle; sonuçları ve tarihleri en alttaki günlüğe yaz.

## Adımlar
- [x] **0. Repo ve sadeleştirme** — yeni repo, backend yeniden yazıldı (Entra'ya hazır), frontend budandı
- [x] **1. Hesaplar ve güvenlik ağı** — rehber: `docs/adim1_hesaplar.md`. Azure ve AWS'de 5 $ bütçe
      alarmı (📸 1–2); araçlar (Terraform, AWS CLI, Azure CLI `~/.local` altına kuruldu, JDK 17 apt ile);
      Entra'da app registration açılabiliyor mu kontrol et. Docker gerekmiyor (imajı CI oluşturur).
- [x] **2. Terraform temeli** — state için Storage hesabı (elle, README'de gerekçeli); `infra/azure`,
      `infra/aws` iskeleti, provider'lar, remote backend
- [x] **3. Azure çekirdeği** — resource group, Log Analytics, Container Apps env + app, MySQL, Key Vault,
      managed identity, Static Web App; backend imajı GHCR'de
- [x] **4. Entra ID** — app registration (SPA redirect + expose API + app role Admin), Terraform `azuread`
      provider ile; kendine Admin rolü ata; uçtan uca giriş testi
- [x] **5. AWS** — private S3 bucket, Lambda (thumbnail), S3 event, IAM; API'de presigned URL ucu;
      Azure → AWS kimlik doğrulaması (bkz. decisions.md D6)
- [x] **6. GA4** — property + web stream, measurement id'yi CI'a ver, Realtime'da olayı gör
- [x] **7. CI/CD** — PR: backend test, frontend build, `terraform fmt/validate/plan`; main: apply + deploy;
      OIDC (Azure federated credential, AWS IAM OIDC role)
- [ ] **8. README** — diyagram, bulut/neden tablosu, deploy adımları, maliyet + ekran görüntüsü, elle
      oluşturulanlar listesi
- [ ] **9. Video** — prova, çekim (≤10 dk), YouTube unlisted linki README'ye; ardından `terraform destroy`

## Teslim
- Tarih: **sorulacak**
- Repo public ya da hocayla paylaşılmış olmalı; geçmişte sır olmamalı.

## Günlük
- 2026-12-10: Yeni repo `cloud-shop`. Backend sıfırdan (Spring Boot 3.4, Java 17, Entra resource
  server, 5 API testi geçti). Frontend budama + MSAL + GA4 servis.
- 2026-12-10: Bütçe alarmları kuruldu (Azure 5 $, AWS 5 $), ekran görüntüleri `docs/img/`
  (kişisel bilgiler kapatıldı; orijinaller `docs/img/raw/`, git dışı). Araçlar kuruldu.
  Azure aboneliği kişisel Microsoft hesabının **Default Directory**'sinde (üniversite tenant'ı değil).
- 2026-12-10: `az login` tamam. Entra app registration testi ✅ (oluşturuldu, silindi).
- 2026-12-10: AWS CLI girişi `aws login` ile, profil `cloud-shop` → `user/cloud-shop-admin`,
  bölge eu-central-1; diskte kalıcı anahtar yok. Adım 1'de kalan: root ve IAM kullanıcısı MFA teyidi.
- 2026-12-10: Adım 2 bitti. State: `stcloudshoptf03737` (francecentral, bootstrap script).
  `infra/azure` (azurerm 4.81, azuread 3.10) ve `infra/aws` (aws 6.75) init/apply çalışıyor;
  AWS provider `aws login` profilini kullanabiliyor. Azure RG `rg-cloudshop` polandcentral'da.
  Bölge kısıtı ve SWA sorunu: decisions D10, D12.
- 2026-12-10: Adım 3 (Azure çekirdeği) altyapısı kuruldu: MySQL B1ms + `shop` DB, Key Vault (RBAC),
  API kimliği, Container Apps ortamı (azapi, WorkloadProfiles) + API (yer tutucu imaj, HTTP 200),
  arayüz depolaması (static website). Doğrulama: secret sadece KV referansı; şifre state'te yok;
  plan farkı yok. Kalan: gerçek imaj ve arayüz dosyaları (CI / GHCR gerekiyor), Entra (adım 4).
- 2026-12-10: Adım 4 bitti. `infra/azure/entra.tf`: tek app registration (SPA + API, v2 token,
  scope `access_as_user`, app role `Admin`, tenant geneli izin verildi), Admin rolü kullanıcıya
  (object id `TF_VAR_admin_object_ids` ile, repoda değil). Yerel uçtan uca test ✅: Microsoft girişi,
  admin linkleri, kategori + ürün ekleme, sepet → sipariş, stok 5→3.
  Video için yapılacak: ikinci (admin olmayan) test kullanıcısı — portalda elle, README'ye yazılacak.
- 2026-12-10: GitHub repo (public) `Bozkurt-FeyizAli/cloud-shop`; push öncesi tüm geçmiş tarandı (temiz).
  PR #1 merge edildi; `api-image` iş akışı imajı GHCR'ye yayınladı (paket public, anonim çekilebiliyor).
  **İlk bulut çalıştırması ✅:** API gerçek imajla (MySQL + Key Vault referansı çalışıyor),
  arayüz static website'a elle yüklendi (prod derleme + yer tutucular sed ile). Site:
  `https://stcloudshopwebsekri.z36.web.core.windows.net`. Bu elle deploy adımları adım 7'de CI'a taşınacak.
  Not: static website derin linklerde içerik doğru ama HTTP durumu 404 (bilinen sınırlama).
- 2026-12-11: Adım 5 altyapısı kuruldu (dal `aws/images`): S3 (private, TLS-only, CORS), Lambda
  python3.13 + Pillow (S3 `uploads/` olayı), Entra → AWS OIDC federasyonu + rol. Lambda CLI ile test
  edildi ✅ (1600×900 → 320 px JPEG, CloudWatch'ta `thumbnail_created`), bucket dışarıdan 403 ✅.
  API: presigned upload/GET, `imageKey`; arayüz: admin resim yükleme. Backend 15 test, Lambda 4 test ✅.
  Kalan: yeni API imajı (PR → GHCR) ve bulutta uçtan uca yükleme testi.
- 2026-12-11: **Adım 5 bitti ✅** Bulutta uçtan uca: admin resim yükledi → API (Azure) AWS'ye anahtarsız
  kimlikle presigned link üretti → tarayıcı S3'e yükledi (87 KB PNG) → S3 olayı Lambda'yı tetikledi →
  `thumbs/...jpg` (7 KB), CloudWatch'ta `thumbnail_created`. Federasyon ilk denemede reddedildi
  (AzureADTokenExchange / v2), ayrı Entra kaydı + v1 token ile çözüldü (D18). PR #2, #3.
- 2026-12-11: **Adım 6 bitti ✅** GA4 property "Cloud Shop", web stream, measurement id `G-D2RQEGEE8S`
  (gizli değil; CI'da GitHub variable olacak). Canlı sitede `page_view` ve özel olay `add_to_cart`
  GA4 Realtime'da görüldü. Ders: `index.html` önbelleğe alınıyordu → `Cache-Control: no-cache`
  (CI deploy adımı da bunu yapmalı). Diğer özel olaylar: `purchase_complete`, `upload_product_image`.
- 2026-12-11: **Adım 7 bitti ✅** `infra/cicd` (yerelde uygulanır): Entra "GitHub Actions" kaydı +
  federated credential (PR, production), AWS GitHub OIDC + plan (salt okunur) / deploy rolleri.
  `ci.yml`: 5 kontrol + PR'a ID'siz plan yorumu. `deploy.yml`: image → apply Azure, AWS → API + site.
  PR #4: ilk çalıştırmada AWS reddetti — GitHub bu repo için `sub`'ı ID'li (değiştirilemez) biçimde
  gönderiyor (CloudTrail), D19. Merge sonrası deploy: `image` testinde 1 kez rastgele hata (yeniden
  denemede geçti), `infra` (OIDC ile apply, Lambda güncellendi) ve `app` ✅. Elle deploy artık yok.
  Rastgele "test" hatası aslında Maven wrapper'ın Maven'ı indirirken ağ hatası almasıymış;
  CI artık runner'daki hazır `mvn`'i kullanıyor.
- 2026-12-11: README: Mermaid mimari diyagramı, güvenlik notları, maliyet (tahmin + gerçek: Azure
  0,0006 $, MySQL 0 $ → öğrenci ücretsiz teklifi geçerli; AWS 0 $), geliştirmeler, öğrenilenler.
  Bekleyen: maliyet ekran görüntüleri (`docs/img/cost-azure.png`, `cost-aws.png`), video linki.
