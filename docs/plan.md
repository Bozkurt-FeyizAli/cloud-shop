# İş planı ve durum

Tek kişilik proje. Her adım bitince işaretle; sonuçları ve tarihleri en alttaki günlüğe yaz.

## Adımlar
- [x] **0. Repo ve sadeleştirme** — yeni repo, backend yeniden yazıldı (Entra'ya hazır), frontend budandı
- [ ] **1. Hesaplar ve güvenlik ağı** — rehber: `docs/adim1_hesaplar.md`. Azure ve AWS'de 5 $ bütçe
      alarmı (📸 1–2); araçlar (Terraform, AWS CLI, Azure CLI `~/.local` altına kuruldu, JDK 17 apt ile);
      Entra'da app registration açılabiliyor mu kontrol et. Docker gerekmiyor (imajı CI oluşturur).
- [x] **2. Terraform temeli** — state için Storage hesabı (elle, README'de gerekçeli); `infra/azure`,
      `infra/aws` iskeleti, provider'lar, remote backend
- [ ] **3. Azure çekirdeği** — resource group, Log Analytics, Container Apps env + app, MySQL, Key Vault,
      managed identity, Static Web App; backend imajı GHCR'de
- [ ] **4. Entra ID** — app registration (SPA redirect + expose API + app role Admin), Terraform `azuread`
      provider ile; kendine Admin rolü ata; uçtan uca giriş testi
- [ ] **5. AWS** — private S3 bucket, Lambda (thumbnail), S3 event, IAM; API'de presigned URL ucu;
      Azure → AWS kimlik doğrulaması (bkz. decisions.md D6)
- [ ] **6. GA4** — property + web stream, measurement id'yi CI'a ver, Realtime'da olayı gör
- [ ] **7. CI/CD** — PR: backend test, frontend build, `terraform fmt/validate/plan`; main: apply + deploy;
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
