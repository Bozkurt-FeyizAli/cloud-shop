# CLAUDE.md

Bulut Bilişim dersi proje ödevi (tek kişi: Feyiz Ali Bozkurt). Küçük bir e-ticaret sitesi,
**Azure + AWS** üzerinde; giriş Entra ID, analitik GA4, altyapı Terraform, CI/CD GitHub Actions + OIDC.

## Önce bunları oku
- `docs/plan.md` — adımlar, durum kontrol listesi, günlük
- `docs/decisions.md` — kararlar ve nedenleri
- `docs/api.md` — backend ↔ frontend sözleşmesi
- `docs/sunum_notlari.md` — video akışı, **toplanacak ekran görüntüleri**, konuşma notları

## Yapı
- `backend/` Spring Boot 3.4, Java 17, Entra resource server. Test: `./mvnw test` (H2, token simülasyonu).
- `frontend/` Angular 19 standalone, MSAL, GA4. Build: `npx ng build --configuration production`
  → `dist/cloud-shop/`. Prod ortam değerleri `__PLACEHOLDER__`; CI sed ile doldurur.
- `infra/azure` (RG polandcentral, MySQL, Key Vault, Container Apps (azapi ortam), static website,
  Entra: "Cloud Shop" + "Cloud Shop - AWS federation" kayıtları), `infra/aws` (eu-central-1: private S3,
  thumbnail Lambda, Entra OIDC provider + `cloudshop-api-from-azure` rolü). State: `stcloudshoptf03737`.
  Stack'ler birbirinin çıktısını remote state'ten okur (D17). Uygulama sırası: azure → aws (→ azure).
  Komutlar: `infra/README.md`. Admin rolü için `TF_VAR_admin_object_ids='["<az ad signed-in-user show --query id>"]'`.
- `.github/workflows/api-image.yml`: PR'da test+build, main'de GHCR'ye push. Tam CI/CD (plan/deploy, OIDC) henüz yok.
- `functions/thumbnail/` Lambda (Python 3.13 + Pillow). Paket: `bash functions/thumbnail/build.sh`
  (AWS plan/apply öncesi şart). Test: venv'de `pytest functions/thumbnail`.
- `infra/azure/admin.auto.tfvars` (git dışı) admin object id'sini tutar; yoksa plan Admin rolünü siler!

## Şu anki durum (11 Ara 2026)
Adım 0–6 bitti: uygulama bulutta uçtan uca çalışıyor (giriş, sipariş, S3'e resim + Lambda küçük resim,
anahtarsız Azure→AWS federasyonu, GA4 özel olay). Sıradaki: **adım 7 CI/CD** (PR'da test + plan,
main'de apply + deploy, OIDC). Şu an API imajı CI'da derleniyor ama deploy (az containerapp update)
ve arayüz yükleme (ng build + sed + upload-batch, index.html `no-cache`) **elle** yapılıyor;
komutlar bu oturumda kullanıldı, CI'a taşınacak. Sonra 8 README, 9 video. Ayrıntı: `docs/plan.md`.

## Kurallar
- Türkçe konuş, basit terimler; teknik terimi kısaca açıkla.
- Planlama sorusunda sadece açıkla; kodu açıkça isteyince yaz.
- Commit mesajları İngilizce, kısa. **Push etmeden önce sor.** main'e doğrudan değil, dal aç;
  main'e PR ile (GitHub: `Bozkurt-FeyizAli/cloud-shop`, public, SSH remote). gh CLI yok: PR'ı kullanıcı web'den açar.
- Repoya **asla** sır, tfstate, tfvars koyma. Ekran görüntülerinde anahtar/şifre görünmesin.
- Maliyet: toplam < 30 $. Ücretli bir kaynak eklemeden önce kullanıcıya söyle.
- Yeni karar → `docs/decisions.md`; adım bitince `docs/plan.md`; videoda gösterilecek bir şey
  çıkınca `docs/sunum_notlari.md`.

## Ortam notları
- Varsayılan `java` 11; JDK 17 kurulu: backend için `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./mvnw test`.
- Terraform, Azure CLI (venv: `~/.local/azure-cli`), AWS CLI (`~/.local/aws-cli`) sudo'suz `~/.local/bin` altında.
- sudo şifre ister: sudo gereken komutu kullanıcının terminalinde çalıştır, şifreyi kullanıcı girer.
- Docker yok ve gerekmiyor (imaj CI'da oluşturulur).
