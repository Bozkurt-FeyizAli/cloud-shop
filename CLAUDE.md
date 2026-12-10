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
- `infra/azure`, `infra/aws`, `functions/`, `.github/workflows/` — henüz yok.

## Kurallar
- Türkçe konuş, basit terimler; teknik terimi kısaca açıkla.
- Planlama sorusunda sadece açıkla; kodu açıkça isteyince yaz.
- Commit mesajları İngilizce, kısa. **Push etmeden önce sor.** main'e doğrudan değil, dal aç
  (ilk commit hariç).
- Repoya **asla** sır, tfstate, tfvars koyma. Ekran görüntülerinde anahtar/şifre görünmesin.
- Maliyet: toplam < 30 $. Ücretli bir kaynak eklemeden önce kullanıcıya söyle.
- Yeni karar → `docs/decisions.md`; adım bitince `docs/plan.md`; videoda gösterilecek bir şey
  çıkınca `docs/sunum_notlari.md`.

## Ortam notları
- Makinede Java 11 var; Spring Boot 3 için JDK 17 gerekli (`sudo apt install openjdk-17-jdk`).
- Docker, Terraform, Azure CLI, AWS CLI henüz kurulu değil (plan adım 1).
