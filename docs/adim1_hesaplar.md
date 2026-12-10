# Adım 1 — Hesaplar ve güvenlik ağı

Bu adımı **hiçbir kaynak kurmadan önce** bitir. Ödev bütçe alarmını "her şeyden önce" istiyor
ve videoda/README'de kanıtı isteniyor. Her 📸 işaretinde ekran görüntüsü al, `docs/img/` altına
koy (dosya adları aşağıda). Görüntüde kart numarası, e-posta, hesap numarası görünüyorsa kırp
ya da üstünü kapat.

## 1.1 Azure bütçe alarmı (5 $)

1. https://portal.azure.com → üstteki aramaya **Subscriptions** → *Azure for Students* aboneliğini aç.
2. Sol menü **Cost Management → Budgets** → **+ Add**.
3. Doldur:
   - Scope: Azure for Students aboneliği (otomatik gelir)
   - Name: `cloud-shop-budget`
   - Reset period: **Monthly**
   - Creation date: bugün; Expiration date: 2027 ortası yeterli
   - Amount: **5**
4. **Next** → Alert conditions:
   - Type *Actual*, %**50** (2,5 $)
   - Type *Actual*, %**100** (5 $)
   - Type *Forecasted*, %**100**
   - Alert recipients: kendi e-postan
5. **Create**.
6. 📸 `azure-budget.png` — bütçe listesi ya da bütçenin detay sayfası.

> Azure for Students aboneliğinde "Budgets" menüsü gri/hatalıysa bana söyle: o zaman aynı
> bütçeyi Azure CLI ile oluşturmayı deneriz (`az consumption budget create`). O da olmazsa
> kanıt olarak **Cost Management → Cost analysis** ve kalan kredi ekranı kullanılır; README'de
> gerekçesiyle yazarız.

## 1.2 AWS hesabı ve bütçe (5 $)

AWS hesabın yoksa: https://aws.amazon.com → *Create an AWS Account*. Kart ister (doğrulama
için küçük bir provizyon çekip iade eder). **Free plan**'ı seç (paid plan değil): free plan'da
kredi bitince hesap durur, sürpriz fatura gelmez.

1. Root hesapla girince sağ üst → **Billing and Cost Management** → sol menü **Budgets** →
   **Create budget**.
2. **Use a template** → **Monthly cost budget**.
   - Budget name: `cloud-shop-budget`
   - Budgeted amount: **5.00**
   - Email recipients: kendi e-postan
3. **Create budget**. (Şablon %85 ve %100 gerçekleşen + %100 tahmin uyarılarını kendisi kurar.)
4. 📸 `aws-budget.png` — Budgets listesi.
5. Güvenlik (kısa ama önemli): root hesaba **MFA** ekle (sağ üst → Security credentials →
   Assign MFA device). Root için erişim anahtarı (access key) **oluşturma**.

## 1.3 Bilgisayardaki araçlar

Claude kurdu (`~/.local` altına, sudo'suz): **Terraform**, **AWS CLI v2**, **Azure CLI**.
Senin yapacağın tek şey JDK 17 (kendi terminalinde):

```bash
sudo apt install -y openjdk-17-jdk
```

Kontrol:

```bash
terraform -version && aws --version && az version -o table
```

## 1.4 Azure'a CLI ile giriş

```bash
az login
```

Tarayıcı açılır, okul hesabınla gir. Sonra:

```bash
az account show -o table
```

`Azure for Students` görünmeli.

## 1.5 Entra kontrolü: app registration açabiliyor muyuz?

Giriş (Entra ID) için bir "app registration" gerekiyor. Üniversite tenant'ında öğrencilere
kapalı olabilir. Deneme (oluşturup hemen siler):

```bash
az ad app create --display-name cloud-shop-test --query appId -o tsv
```

- Bir GUID dönerse ✅ açık. Silmek için: `az ad app delete --id <dönen-guid>`
- `Insufficient privileges` hatası verirse ❌ kapalı → plan B: ücretsiz bir
  **Entra External ID** tenant'ı açarız (Claude ile birlikte).

Sonucu Claude'a söyle; decisions.md D3'e yazılacak.

## 1.6 AWS'ye CLI ile giriş (sadece kurulum aşaması için)

Root anahtarı yerine, sadece senin bilgisayarında kullanılacak kısa ömürlü giriş:
AWS konsolu → **IAM Identity Center** → Enable → kendine bir kullanıcı + `AdministratorAccess`
permission set. Sonra:

```bash
aws configure sso
```

(Bu adımı Claude ile birlikte yapabiliriz. CI tarafı ise OIDC ile ayrı kurulacak; orada hiç
kalıcı anahtar olmayacak.)

## Bitti sayılması için
- [x] 📸 azure-budget1/2.png
- [x] 📸 aws-budget.png
- [ ] AWS root MFA
- [x] JDK 17 kurulu
- [x] `az login` çalıştı, abonelik görünüyor
- [x] Entra app registration testi: ✅ açık
- [ ] `aws sts get-caller-identity` çalışıyor (SSO ile)
