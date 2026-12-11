# Kararlar

Her karar: ne, neden, alternatif. Yeni karar alındıkça ekle.

**D1 — Eski e-ticaret projesini temel al, ama yeni repo aç (10 Ara).**
Eski repoda (`E-Commerce-Website`, public) Stripe test anahtarı ve DB şifresi git geçmişinde;
ödev "geçmişte sır yok" istiyor. Kod kopyalandı, geçmiş alınmadı.
Ayrıca eski Stripe test anahtarı Stripe panelinden yenilenmeli (roll).

**D2 — Backend'i küçük ve temiz yeniden yaz (10 Ara).**
Eski backend ~5.000 satır, 20+ tablo; ciddi yetki hataları vardı (siparişlerim sabit kullanıcı 1,
sepet uçları URL'deki userId'ye güveniyor). Giriş sistemi zaten Entra ile değişecekti.
Aynı veri modeli korundu (kategori, ürün, sepet, sipariş), MySQL korundu.

**D3 — Kimlik: tek Entra app registration, v2 token, app role `Admin` (10 Ara).**
Aynı kayıt hem SPA (redirect URI) hem API (expose an API, scope `access_as_user`) olur;
token'ın audience'ı bu kaydın client id'si. `requestedAccessTokenVersion = 2` olmalı ki issuer
`https://login.microsoftonline.com/<tenant>/v2.0` olsun. Kullanıcı tablosu `oid` claim'i ile eşlenir.
Alternatif (iki ayrı kayıt: SPA + API) daha "doğru" ama ödev için gereksiz karmaşık.
Risk: üniversite tenant'ında app registration kapalı olabilir → o zaman Entra External ID tenant.
Güncelleme (10 Ara): abonelik kişisel hesabın Default Directory'sinde; kullanıcı tenant sahibi,
bu yüzden app registration ve app role ataması büyük ihtimalle serbest.
✅ Doğrulandı (10 Ara): `az ad app create` + `az ad sp create` çalıştı (test kaydı silindi).
Plan B (External ID tenant) gerekmiyor. Tenant: `<kullanıcı>.onmicrosoft.com` (Default Directory).

**D4 — Backend: Azure Container Apps (consumption), imaj GHCR'de (10 Ara).**
Sıfıra iner, ücretsiz kota var. Azure Container Registry Basic ~5 $/ay olduğu için imaj GitHub
Container Registry'de (public paket) tutulur. Bedeli: soğuk başlangıç 20–40 sn (Java).

**D5 — Veritabanı: Azure Database for MySQL Flexible Server B1ms (10 Ara).**
Eski proje MySQL; JPA kodu değişmeden çalışır. Azure SQL ücretsiz teklif SQL Server lehçesi
ister. Ücretsiz değilse sadece demo günlerinde açık tutulacak.

**D6 — Azure → AWS kimlik: anahtarsız federasyon (11 Ara, Seçenek A).**
API'nin user-assigned managed identity'si Container Apps kimlik ucundan Entra token'ı alır
(audience `api://AzureADTokenExchange`, issuer `login.microsoftonline.com/<tenant>/v2.0`,
sub = kimliğin object id'si). AWS'de bu issuer için IAM OIDC provider + rol
(`cloudshop-api-from-azure`); trust policy `aud` ve `sub`'ı birebir kontrol eder. Java'da
`StsAssumeRoleWithWebIdentityCredentialsProvider` 1 saatlik kimliği otomatik yeniler.
Rol yetkisi: `uploads/*` PUT, `uploads/*` + `thumbs/*` GET (sadece presigned link üretmek için).
Hiçbir yerde AWS anahtarı yok. (Yedek plan B — Key Vault'ta IAM anahtarı — gerekmedi.)

**D7 — Sadeleştirme kapsamı (10 Ara).**
Çıkanlar: ödeme (Stripe), Google giriş, kendi şifre sistemi, satıcı paneli, şikayet, kargo takibi,
yorumlar, PDF/sözleşme, admin istatistik, Cloudinary, SSR. Kalanlar: kategori, ürün, sepet,
sipariş, admin ürün/kategori/sipariş listesi.

**D8 — Dil (10 Ara).** Arayüz Türkçe. README İngilizce (ödev metni İngilizce, hoca okuyacak);
iç notlar (`docs/`) Türkçe.

**D9 — AWS: bölge eu-central-1; yerel CLI girişi `aws login` + IAM kullanıcısı (10 Ara).**
Identity Center için AWS Organizations gerekiyor (free plan hesapta kısıtlı olabilir). AWS CLI'ın
yeni `aws login` komutu konsol girişinden kısa ömürlü kimlik alıyor; kalıcı access key yok.
Root sadece faturalama/MFA için. CI ayrı: GitHub OIDC → IAM role.

**D10 — Azure bölgesi: Poland Central (10 Ara).**
Azure for Students politikası sadece norwayeast, francecentral, switzerlandnorth, polandcentral,
spaincentral'a izin veriyor. MySQL Flexible B1ms bunlardan yalnızca polandcentral ve spaincentral'da
açılabiliyor (`az mysql flexible-server list-skus`). Tüm Azure kaynakları polandcentral'da.
State depolaması francecentral'da kaldı (bağımsız). AWS: eu-central-1 (Frankfurt).

**D11 — Terraform state: tek Azure Storage, iki anahtar (10 Ara).**
`stcloudshoptf03737/tfstate` içinde `azure.tfstate` ve `aws.tfstate`. Bootstrap script'iyle elle
(tek elle yapılan kaynak; README'de gerekçeli). Paylaşılan anahtar kapalı, erişim Entra + RBAC,
blob versiyonlama + 14 gün soft delete. Kilit: Azure blob lease.

**D12 — Static Web Apps bu abonelikte açılamıyor (10 Ara) → arayüz barındırma kararı bekliyor.**
SWA sadece westeurope/eastus2/westus2/centralus/eastasia'da kurulabiliyor; hepsi politikayla yasak.
Seçenekler: (A) Azure Storage static website (polandcentral), (B) AWS S3 (private) + CloudFront.
✅ Karar (10 Ara): **A**. Daha az parça; bulutlar arası iletişim şartı S3 + Lambda ile zaten var.
Site `https://<hesap>.z*.web.core.windows.net`; Angular yolları için 404 belgesi = index.html.

**D13 — MySQL erişimi: "Allow Azure services" + TLS zorunlu (10 Ara).**
Consumption Container Apps'in sabit çıkış IP'si yok; özel ağ (VNet + private endpoint) için ayrı
"workload profile" ortamı ve ek ücret gerekir. Ödünleşim: Azure içinden gelen bağlantılara açık,
ama şifre + TLS zorunlu. README'de "geliştirme fikri" olarak VNet entegrasyonu yazılacak.

**D14 — DB şifresi Terraform state'ine yazılmıyor (10 Ara).**
`ephemeral "random_password"` (apply sırasında üretilir, state/plan'a girmez) → MySQL'e
`administrator_password_wo`, Key Vault'a `value_wo` (write-only) ile gönderilir. Container App
şifreyi Key Vault referansı ile managed identity üzerinden okur. Döndürme: `db_password_version`'ı artır.

**D15 — Container Apps ortamı azapi ile, `environmentMode = WorkloadProfiles` (10 Ara).**
Bu bölgede yeni ortamlar varsayılan olarak **Express** modunda açılıyor; Express, Key Vault
referanslı secret'ları reddediyor (`ExpressKeyVaultSecretsNotSupported`). `Standard` modu bölgede yok;
`WorkloadProfiles` + ücretsiz "Consumption" profili çalışıyor (yine sıfıra iner). azurerm bu alanı
bilmediği için sadece ortam `azapi_resource` (API 2026-07-01) ile; uygulama azurerm ile.
Loglar Azure Monitor diagnostic setting ile Log Analytics'e (çalışma alanı anahtarı state'e girmez).
Not: abonelik bölge başına **en fazla 1** ortam açabiliyor; silinen ortam bir süre bu kotayı tutuyor.

**D16 — Resim akışı: presigned URL + deterministik küçük resim anahtarı (11 Ara).**
Dosya API'den geçmez (Container App belleği/ağı yorulmaz): tarayıcı S3'e presigned PUT ile yükler.
Lambda `uploads/X.ext` → `thumbs/X.jpg` yazar; API aynı anahtarı türettiği için AWS'den Azure'a
geri çağrı (callback) gerekmez. Bucket private; görüntüleme 1 saatlik presigned GET ile.
Bedel: link her yanıtta değiştiği için tarayıcı önbelleği zayıf (küçük proje için sorun değil).

**D17 — İki stack birbirinin çıktısını remote state'ten okur (11 Ara).**
AWS stack Azure'dan tenant, API kimliği object id'si, site adresini; Azure stack AWS'den bucket,
rol ARN'i, bölgeyi okur (`terraform_remote_state`, aynı Azure Storage). Döngüyü kırmak için Azure
tarafında `defaults` var. İlk kurulum sırası: azure → aws → azure. Sonrasında her sıra çalışır.

**D18 — Federasyon token'ı: `api://AzureADTokenExchange` yerine ayrı Entra kaydı, v1 token (11 Ara).**
İlk deneme (aud `api://AzureADTokenExchange`, issuer `login.microsoftonline.com/<tenant>/v2.0`) AWS
STS'de hep `InvalidIdentityToken: could not be validated` verdi. Önce sertifika parmak izi sanıldı
(login.microsoftonline.com iki farklı zincir sunuyor; ikisi de eklendi) ama hata sürdü.
Yaygın ve çalışan desene geçildi: "Cloud Shop - AWS federation" kaydı (kimlik bilgisi yok, sadece
audience), `requested_access_token_version = 1` → issuer `https://sts.windows.net/<tenant>/`,
aud `api://<client-id>`. AWS OIDC sağlayıcısı bu issuer'a güvenir; trust policy `aud` + `sub`.
API token'ın gizli olmayan alanlarını (iss, aud, ver, kid, sub) loglar — token'ın kendisi asla.

**D19 — CI/CD kimlikleri ayrı `infra/cicd` stack'inde, sadece yerelde uygulanır (11 Ara).**
GitHub Actions Azure'a ve AWS'ye OIDC ile girer; repoda/GitHub'da bulut anahtarı yok.
Azure: "Cloud Shop - GitHub Actions" kaydı, iki federated credential (PR'lar, `production`
environment), abonelikte Contributor + `rg-cloudshop`'ta RBAC Admin + state'e blob yazma + Graph
(kendi sahip olduğu kayıtları yönetme). Ödünleşim: tek kişilik öğrenci aboneliği için geniş;
PR ve deploy için ayrı Azure kimlikleri bir geliştirme fikri.
AWS: PR'lar için salt okunur rol (`ReadOnlyAccess`), deploy için PowerUser + sadece uygulamanın
kendi IAM rolleri/Entra sağlayıcısı üzerinde IAM yetkisi: pipeline kendi yetkisini genişletemez.
GitHub bu repo için OIDC `sub`'ı değiştirilemez biçimde gönderiyor:
`repo:Bozkurt-FeyizAli@153587792/cloud-shop@1491302513:pull_request` (CloudTrail'de görüldü);
güven kuralları bu biçime göre (silinip aynı adla açılan bir repo bu güveni kullanamaz).
