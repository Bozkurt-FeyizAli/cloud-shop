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
- `infra/azure` (uygulandı: RG polandcentral, MySQL, Key Vault, Container Apps (azapi ortam), static website,
  Entra app registration), `infra/aws` (iskelet, eu-central-1). State: Azure Storage `stcloudshoptf03737`.
  Komutlar: `infra/README.md`. Admin rolü için `TF_VAR_admin_object_ids='["<az ad signed-in-user show --query id>"]'`.
- `.github/workflows/api-image.yml`: PR'da test+build, main'de GHCR'ye push. Tam CI/CD (plan/deploy, OIDC) henüz yok.
- `functions/` (Lambda) henüz yok.

## Şu anki durum (10 Ara 2026)
Adım 0–4 bitti, uygulama bulutta çalışıyor (site + API + MySQL). Sıradaki: adım 5 (AWS S3 + Lambda),
sonra 6 (GA4), 7 (CI/CD + OIDC). Ayrıntı ve günlük: `docs/plan.md`. Ara verirken MySQL durdurulabilir
(`infra/README.md`).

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
