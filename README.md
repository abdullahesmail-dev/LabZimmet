
# LabZimmet

**University Laboratory Equipment Reservation & Inventory Management System**

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![Database](https://img.shields.io/badge/Database-H2-3568A8)
![Status](https://img.shields.io/badge/Status-In_Development-orange)

## Overview

LabZimmet is a web-based system designed to manage university laboratory equipment, inventory, and reservations.

The platform allows students to browse available equipment, submit reservation requests, and track their reservation status. Laboratory administrators can manage equipment records, review requests, approve reservations, and record equipment checkout and return.

LabZimmet distinguishes between equipment types and individual physical units, making it possible to maintain inventory records and track equipment custody.

> **Project Status:** An academic software project under active development, intended for learning and local demonstration. It has not yet been validated for production use.

---

## Features

### Student Features

- Browse laboratory equipment with images and detailed information.
- Search for equipment by name or model.
- Create an account and sign in securely.
- Request equipment for selected dates.
- View personal reservation records.
- Track reservation status.

### Administrator Features

- Review incoming reservation requests.
- Approve or reject reservations.
- Assign physical equipment units to approved reservations.
- Record equipment checkout and return.
- Manage inventory by university and department.
- Register new equipment types.
- Increase equipment stock.
- Upload equipment images.

### Security

- Role-based authentication and authorization.
- Password hashing with BCrypt.
- Spring Security integration.
- CSRF protection.
- Server-side input validation.
- Student-specific reservation records.

---

## Technology Stack

| Category | Technology |
|----------|------------|
| Backend | Java 25 |
| Framework | Spring Boot 4.1.2 |
| Architecture | Spring MVC |
| Frontend | HTML5, CSS3, JavaScript |
| Template Engine | Thymeleaf |
| Security | Spring Security |
| Database | H2 Database |
| Persistence | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Testing | JUnit, Spring Boot Test |
| Development Environment | Visual Studio Code |

---

## System Workflow

The reservation process follows five main stages.

### 1. Equipment Discovery

Students browse the equipment catalog and select the equipment they need.

### 2. Reservation Request

Students choose their intended reservation dates and submit a request.

New requests are initially marked as `PENDING`.

### 3. Administrator Review

An administrator reviews the request and either approves or rejects it.

When approving a reservation, the administrator assigns a specific physical equipment unit.

### 4. Equipment Checkout

After an approved reservation is ready, laboratory staff record the physical handover of the equipment.

### 5. Equipment Return

When the equipment is returned, staff record the return and preserve the reservation history.

---

## Project Structure

```text
LabZimmet/
│
├── .mvn/
│   └── wrapper/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── labzimmet/
│   │   │           ├── config/
│   │   │           ├── controller/
│   │   │           ├── entity/
│   │   │           ├── repository/
│   │   │           ├── service/
│   │   │           └── LabzimmetApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── images/
│   │       │
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   ├── equipment.html
│   │       │   ├── reservations.html
│   │       │   └── admin.html
│   │       │
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

Runtime database files, backups, and uploaded images should remain outside the public repository.

---

## Getting Started

### Prerequisites

Make sure the following tools are available:

- Java Development Kit (JDK) 25
- Git
- Visual Studio Code or another Java IDE

The project includes Maven Wrapper, so Maven does not need to be installed separately.

### Installation

**1. Clone the repository**

Open your GitHub repository, copy its HTTPS URL, and run:

```bash
git clone <repository-url>
```

Replace `<repository-url>` with the actual URL.

**2. Open the project directory**

```bash
cd LabZimmet
```

**3. Run the application**

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

**4. Open the application**

After the server starts, navigate to:

http://localhost:8080

### Database Configuration

LabZimmet uses a local H2 database for development.

The database stores:

- Student and administrator accounts.
- Universities and departments.
- Equipment types and physical units.
- Reservation requests and statuses.
- Equipment assignment and return records.

The application uses file-based database storage. Database and uploaded-image paths depend on the application's working directory.

---

## Administrator Setup

For first-time local setup, an administrator account can be created using environment variables.

On Windows PowerShell:

```powershell
$env:LABZIMMET_BOOTSTRAP_ADMIN = "true"

$env:LABZIMMET_ADMIN_NAME = "Local Administrator"

$env:LABZIMMET_ADMIN_EMAIL = "admin@example.test"

$adminPassword = Read-Host "Administrator password" -AsSecureString

$env:LABZIMMET_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $adminPassword).Password

.\mvnw.cmd spring-boot:run
```

Use a unique password containing at least 12 characters and no more than 72 UTF-8 bytes.

After creating the administrator account, disable the bootstrap flag for subsequent launches.

A new database also requires initial university and department records. The project's optional demo inventory seeder can provide sample data when enabled for local development.

**Never commit administrator passwords or other credentials to the repository.**

---

## Main Application Pages

| Page | Route | Description |
|------|-------|-------------|
| Home | `/` | Application overview |
| Equipment | `/ekipmanlar` | Equipment catalog and reservations |
| My Reservations | `/rezervasyonlar` | Personal reservation history |
| Administration | `/yonetim` | Reservation and inventory management |

The application interface is primarily in Turkish.

---

## Running Tests

The project includes automated tests for application functionality and selected security and reservation workflows.

Run the test suite on Windows:

```powershell
.\mvnw.cmd test
```

On macOS or Linux:

```bash
./mvnw test
```

---

## Development Roadmap

Planned improvements include:

- Stronger equipment checkout and overdue custody safeguards.
- Improved availability checking for selected date ranges.
- Further validation of reservation editing and cancellation.
- Reservation extension and shortening workflows.
- Equipment condition monitoring.
- Improved administrator usability.
- Database migrations and backup procedures.
- Expanded integration testing.
- Improved responsive design.

---

## Security Considerations

Before making the repository public, ensure that the following files and directories are excluded from version control:

```gitignore
/data/
/backups/
/uploads/
/target/

.env
.env.*
!.env.example

*.log
```

These rules should be merged into the existing `.gitignore`.

Git ignore rules do not remove files that were already committed.

Review the repository history, application settings, and configuration files before publishing.

**LabZimmet is not currently intended for production deployment without additional security, persistence, and operational validation.**

---

## Contributing

Bug reports, suggestions, and improvements are welcome.

Contributions should maintain the existing project architecture, include appropriate tests, and avoid unnecessary changes to established reservation and inventory rules.

---

## License

No open-source license has been declared yet.

A `LICENSE` file should be added if the project is intended for open-source distribution.

-------------------

<div align="center">

# LabZimmet

**Üniversite laboratuvarları için ekipman rezervasyon, zimmet ve envanter yönetim sistemi**

[![Java CI](https://github.com/abdullahesmail-dev/LabZimmet/actions/workflows/ci.yml/badge.svg)](https://github.com/abdullahesmail-dev/LabZimmet/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-STUDENT%20%7C%20ADMIN-6DB33F?logo=springsecurity&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Server_Side_Rendering-005F0F?logo=thymeleaf&logoColor=white)
![H2](https://img.shields.io/badge/H2-File_Database-3568A8)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)
[![Architecture diagram](https://gitdiagram.com/diagram-badge.svg)](https://gitdiagram.com/abdullahesmail-dev/labzimmet?utm_source=readme&utm_medium=badge)

[Genel Bakış](#genel-bakış) ·
[Özellikler](#öne-çıkan-özellikler) ·
[Mimari](#mimari) ·
[Veri Modeli](#veri-modeli) ·
[Yaşam Döngüsü](#rezervasyon-yaşam-döngüsü) ·
[Eşzamanlılık](#eşzamanlılık-ve-veri-bütünlüğü) ·
[Güvenlik](#güvenlik) ·
[Kurulum](#kurulum-ve-çalıştırma) ·
[Testler](#testler-ve-ci)

</div>

---

## Genel Bakış

LabZimmet, üniversite laboratuvarlarındaki ekipmanların öğrenciler tarafından **tarih aralığına göre talep edilmesini**, yöneticiler tarafından **onaylanıp belirli bir fiziksel cihaza atanmasını**, **teslim edilmesini** ve **iade alınmasını** yöneten bir web uygulamasıdır.

Sistem iki kavramı bilinçli olarak ayırır:

- **Ekipman türü** (örneğin "Arduino Uno"): öğrencinin katalogda gördüğü ve talep ettiği şey.
- **Fiziksel cihaz** (benzersiz envanter kodlu birim): yöneticinin onay sırasında atadığı ve teslim edilen gerçek nesne.

Bu ayrım sayesinde her cihazın kimde olduğu bilinir, aynı cihaz aynı anda iki kişiye verilemez ve gecikmiş bir cihaz yeni rezervasyonlara atanamaz.

> **Not:** Proje, Isparta Uygulamalı Bilimler Üniversitesi Bilgisayar Mühendisliği **BLG-421-A İleri Java Programlama** dersi kapsamında geliştirilmiş akademik bir çalışmadır. Arayüz dili Türkçedir. Üretim ortamı için tasarlanmamıştır (bkz. [Bilinen Sınırlamalar](#bilinen-sınırlamalar-ve-yol-haritası)).

### Çözdüğü Problemler

| Problem | LabZimmet'in yaklaşımı |
|---|---|
| Aynı ekipmanın aynı tarihlerde birden fazla kişiye verilmesi | Tarih aralığına göre müsaitlik kontrolü; talep oluştururken **ve** onay sırasında tekrar doğrulama |
| Cihazın kimde olduğunun bilinmemesi | Her fiziksel cihaz için benzersiz envanter kodu ve teslim/iade zaman damgaları |
| Eşzamanlı yönetici işlemlerinde çakışma | Sabit sırayla pessimistic write kilitleri ve eşzamanlılık testleri |
| Yetkisiz erişim | Rol bazlı yetkilendirme (`STUDENT` / `ADMIN`), CSRF koruması, açıkça izin verilmeyen her adresin reddi |

---

## Öne Çıkan Özellikler

### Öğrenci

- Öğrenci hesabı oluşturma ve giriş yapma.
- Giriş yapmadan rezervasyon talebi göndermeye çalışıldığında girişe yönlendirme; giriş sonrası **talebe kaldığı yerden devam**.
- Ekipman kataloğu: arama, durum filtresi, fotoğraflar ve bugün için **müsait / toplam cihaz** sayısı.
- Tarih aralığı seçerek rezervasyon talebi oluşturma.
- "Rezervasyonlarım" sayfasında durum takibi.
- **Bekleyen** talebin tarihlerini düzenleme veya talebi iptal etme (yalnızca kendi talepleri).

### Yönetici

- Gelen talepleri inceleme; **fiziksel cihaz atayarak onaylama** veya reddetme.
- Cihaz teslimi ve iade alma; aktif zimmetlerin ve iade süresi geçen cihaz sayısının görüntülenmesi.
- İşlenmiş rezervasyonların geçmişi.
- Üniversite ve bölüm ekleme; bölüme göre ekipman listeleme.
- Yeni ekipman türü ekleme: adet girildiğinde benzersiz envanter kodlu fiziksel cihazlar otomatik üretilir (`LZ-<ekipman no>-<sıra no>`, örn. `LZ-00012-001`).
- Stok artırma, ekipman adı ve modelini düzenleme, ekipman fotoğrafı yükleme.

### Platform

- BCrypt (strength 12) ile parola özetleme, CSRF koruması, rol bazlı erişim.
- Fotoğraf yükleme doğrulaması (dosya imzası, boyut, güvenli dosya adı) ve anlaşılır Türkçe hata mesajları.
- Yönetim ekranında JavaScript ve JSON API ile dinamik çalışan envanter arayüzü.
- Her `push` ve Pull Request'te çalışan GitHub Actions test hattı.

---

## Mimari

### Mimari Diyagram (GitDiagram)

Aşağıdaki diyagram, [GitDiagram](https://gitdiagram.com/abdullahesmail-dev/labzimmet?utm_source=readme&utm_medium=picture) ile depo kodundan üretilmiştir. Görsele tıklayarak etkileşimli sürümü açabilirsiniz.

[![Architecture diagram of abdullahesmail-dev/labzimmet](https://gitdiagram.com/abdullahesmail-dev/labzimmet/diagram.png)](https://gitdiagram.com/abdullahesmail-dev/labzimmet?utm_source=readme&utm_medium=picture)

### Katmanlı Yapı

```mermaid
flowchart LR
    B["Tarayıcı<br/>Thymeleaf + JavaScript"] --> SEC["Spring Security<br/>CSRF · Roller · denyAll"]
    SEC --> C["Controller katmanı<br/>HTTP, doğrulama, yönlendirme"]
    C --> S["Service katmanı<br/>iş kuralları · işlem sınırları · kilitler"]
    S --> R["Repository katmanı<br/>Spring Data JPA"]
    R --> DB[("H2 dosya veritabanı")]
    S --> FS[("uploads/equipment<br/>ekipman fotoğrafları")]
```

Bağımlılık yönü her zaman **Controller → Service → Repository → Entity** şeklindedir. Rezervasyon durum geçişlerinin kuralları (`approve`, `reject`, `checkOut`, `markReturned`, `cancelPending`, `updatePendingDates`) doğrudan `Reservation` varlığının içindedir; böylece geçersiz bir geçiş hangi katmandan çağrılırsa çağrılsın reddedilir.

| Katman | Paket | Sorumluluk |
|---|---|---|
| Yapılandırma | `config` | `SecurityConfig`, `AdminBootstrap`, isteğe bağlı `DemoInventorySeeder` |
| Controller | `controller` | Sayfalar, form işlemleri, JSON API, hata yanıtları |
| Service | `service` | Rezervasyon yaşam döngüsü, envanter, fotoğraf saklama, kullanıcı kaydı |
| Repository | `repository` | Spring Data JPA sorguları (müsaitlik, çakışma, kilitli okuma) |
| Entity | `entity` | `University`, `Department`, `Equipment`, `EquipmentUnit`, `Reservation`, `AppUser` |

---

## Veri Modeli

```mermaid
erDiagram
    UNIVERSITIES ||--o{ DEPARTMENTS : "bölümleri"
    UNIVERSITIES ||--o{ EQUIPMENT : "ekipmanları"
    DEPARTMENTS ||--o{ EQUIPMENT : "ekipmanları"
    EQUIPMENT ||--o{ EQUIPMENT_UNITS : "fiziksel cihazları"
    EQUIPMENT ||--o{ RESERVATIONS : "talep edilen tür"
    APP_USERS ||--o{ RESERVATIONS : "talepleri"
    EQUIPMENT_UNITS |o--o{ RESERVATIONS : "atanan cihaz"

    UNIVERSITIES {
        Long id PK
        String name UK
    }
    DEPARTMENTS {
        Long id PK
        String name
        Long university_id FK
    }
    EQUIPMENT {
        Long id PK
        String name
        String model
        String image_filename
        Long university_id FK
        Long department_id FK
    }
    EQUIPMENT_UNITS {
        Long id PK
        String inventory_code UK
        Long equipment_id FK
    }
    APP_USERS {
        Long id PK
        String fullName
        String email UK
        String passwordHash
        String role
    }
    RESERVATIONS {
        Long id PK
        Long student_id FK
        Long equipment_id FK
        Long equipment_unit_id FK
        LocalDate startDate
        LocalDate endDate
        String status
        Instant createdAt
        Instant checkedOutAt
        Instant returnedAt
    }
```

- `Department` için `(university_id, name)` ikilisi benzersizdir.
- Rezervasyonda `equipment_unit_id`, yönetici onay verene kadar boştur.
- `role` değeri `STUDENT` veya `ADMIN` olabilir.

---

## Rezervasyon Yaşam Döngüsü

```mermaid
stateDiagram-v2
    [*] --> PENDING: Öğrenci talep oluşturur
    PENDING --> APPROVED: Yönetici onaylar ve cihaz atar
    PENDING --> REJECTED: Yönetici reddeder
    PENDING --> CANCELLED: Öğrenci iptal eder
    APPROVED --> CHECKED_OUT: Cihaz teslim edilir
    CHECKED_OUT --> RETURNED: Cihaz iade alınır
    REJECTED --> [*]
    CANCELLED --> [*]
    RETURNED --> [*]
```

| Geçiş | Kim yapar | Koşullar |
|---|---|---|
| `PENDING → APPROVED` | Yönetici | Başlangıç tarihi geçmiş olamaz; tarih aralığında müsait cihaz bulunmalı; seçilen cihaz aynı ekipman türüne ait ve bu aralıkta uygun olmalı |
| `PENDING → REJECTED` | Yönetici | Yalnızca bekleyen talepler |
| `PENDING → CANCELLED` | Öğrenci | Yalnızca kendi bekleyen talebi; cihaz atanmamış olmalı |
| `APPROVED → CHECKED_OUT` | Yönetici | Yalnızca rezervasyon tarihleri içinde; cihaz başka bir öğrencide açık teslimde olmamalı |
| `CHECKED_OUT → RETURNED` | Yönetici | Gerçek iade zamanı kaydedilir |

Bekleyen bir talebin tarihleri, öğrenci tarafından geçmiş tarih seçilmemek şartıyla değiştirilebilir.

### Tarih Bazlı Müsaitlik Kuralları

| Cihazın durumu | İstenen tarih aralığı için etkisi |
|---|---|
| Aralıkla kesişen `APPROVED` rezervasyonu var | Müsait değil |
| `CHECKED_OUT`, beklenen iade tarihi istenen başlangıçtan **önce** | Müsait (iade tarihinden sonraki tarihler için rezervasyon yapılabilir) |
| `CHECKED_OUT`, beklenen iade tarihi istenen başlangıca eşit veya **sonra** | Müsait değil |
| `CHECKED_OUT`, iade tarihi **geçmiş** (gecikmiş) | İade edilene kadar hiçbir ileri tarih için müsait değil |

Aynı kural hem talep oluşturulurken (ekipman türü düzeyinde) hem de onay sırasında (seçilen cihaz düzeyinde) uygulanır.

---

## Eşzamanlılık ve Veri Bütünlüğü

Aynı anda çalışan yönetici işlemlerinin çakışmaması için `PESSIMISTIC_WRITE` kilitleri **her zaman aynı sırayla** alınır:

| İşlem | Kilit sırası |
|---|---|
| Onaylama | rezervasyon → ekipman türü → fiziksel cihaz |
| Teslim etme | rezervasyon → fiziksel cihaz |
| İade alma | rezervasyon → fiziksel cihaz |
| Stok artırma | ekipman türü |
| Ekipman ekleme | bölüm |
| Ekipman düzenleme | bölüm → ekipman türü |
| Ekipman fotoğrafı yükleme | ekipman türü |
| Bölüm ekleme | üniversite |
| Öğrencinin talebini düzenlemesi / iptali | rezervasyon (sahiplik kilit altında doğrulanır) |

Ek güvenceler:

- **Çift teslim engeli:** Bir cihaz henüz iade edilmemişse (`CHECKED_OUT`), başka bir öğrenciye teslim edilemez.
- **Benzersiz envanter kodu:** Veritabanı seviyesinde benzersizlik kısıtı vardır; yeni kodlar, mevcut en büyük sıra numarasından türetilir.
- **Sınırlar:** Bir ekipman türü için en fazla 999 cihaz, tek istekte en fazla 100 cihaz eklenebilir.
- Eşzamanlılık davranışı ayrı entegrasyon testleriyle doğrulanır (bkz. [Testler ve CI](#testler-ve-ci)).

---

## Güvenlik

| Alan | Uygulama |
|---|---|
| Kimlik doğrulama | Form tabanlı giriş; parolalar BCrypt (strength 12) ile saklanır |
| CSRF | Etkin; durum değiştiren tüm isteklerde belirteç gerekir |
| Yetkilendirme | `/yonetim/**` yalnızca `ADMIN`; öğrenci işlemleri `STUDENT`; **açıkça izin verilmeyen her adres reddedilir** (`anyRequest().denyAll()`) |
| Hesap oluşturma | Herkese açık kayıt yalnızca `STUDENT` oluşturur. `ADMIN` hesabı yalnızca ortam değişkenleriyle ve en az 12 karakterlik parolayla oluşturulabilir |
| Sahiplik kontrolü | Öğrenci yalnızca kendi bekleyen talebini düzenleyebilir veya iptal edebilir; başkasının talebi için "bulunamadı" yanıtı döner |
| Girişten sonra yönlendirme | Rezervasyona devam adresi sıkı bir düzenli ifadeyle doğrulanır (açık yönlendirme açığı yok) |
| Dosya yükleme | JPG / PNG / WebP dosya imzası kontrolü, en fazla 5 MB, UUID tabanlı dosya adı, yol geçişi (path traversal) kontrolü, `X-Content-Type-Options: nosniff`; boyut hem tarayıcıda hem sunucuda doğrulanır |
| Gizli bilgiler | Veritabanı, yüklenen fotoğraflar, yedekler ve `.env` dosyaları `.gitignore` ile depo dışında tutulur |

---

## Teknoloji Yığını

| Kategori | Teknoloji |
|---|---|
| Dil / Çalışma zamanı | Java 25 |
| Çatı | Spring Boot 4.1.2, Spring MVC |
| Güvenlik | Spring Security |
| Kalıcılık | Spring Data JPA, Hibernate, H2 (dosya tabanlı) |
| Arayüz | Thymeleaf, HTML5, CSS3, JavaScript |
| Derleme | Maven (Maven Wrapper dahil) |
| Test | JUnit, Spring Boot Test, Spring Security Test, MockMvc |
| CI | GitHub Actions |

---

## Kurulum ve Çalıştırma

### Gereksinimler

- JDK 25
- Git

Maven ayrıca kurulmak zorunda değildir; proje Maven Wrapper içerir.

### 1. Depoyu klonlayın

```bash
git clone https://github.com/abdullahesmail-dev/LabZimmet.git
cd LabZimmet
```

### 2. İlk yönetici hesabını oluşturun

Yönetici hesabı herkese açık kayıt formundan oluşturulamaz. İlk çalıştırmada ortam değişkenleriyle oluşturulur.

**Windows (PowerShell):**

```powershell
$env:LABZIMMET_BOOTSTRAP_ADMIN = "true"
$env:LABZIMMET_ADMIN_NAME      = "Sistem Yöneticisi"
$env:LABZIMMET_ADMIN_EMAIL     = "admin@example.test"
$adminPassword = Read-Host "Yönetici parolası" -AsSecureString
$env:LABZIMMET_ADMIN_PASSWORD  = [System.Net.NetworkCredential]::new("", $adminPassword).Password

.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
export LABZIMMET_BOOTSTRAP_ADMIN=true
export LABZIMMET_ADMIN_NAME="Sistem Yöneticisi"
export LABZIMMET_ADMIN_EMAIL="admin@example.test"
read -s -p "Yönetici parolası: " LABZIMMET_ADMIN_PASSWORD && export LABZIMMET_ADMIN_PASSWORD

./mvnw spring-boot:run
```

- Parola en az **12 karakter**, en fazla **72 UTF-8 bayt** olmalıdır.
- Hesap oluşturulduktan sonra `LABZIMMET_BOOTSTRAP_ADMIN` değişkenini kaldırın; hesap zaten varsa uygulama yeni hesap oluşturmaz.
- Parolayı hiçbir zaman depoya eklemeyin.

### 3. (İsteğe bağlı) Demo envanteri

Boş bir veritabanında hızlıca denemek için örnek üniversite, bölüm ve dört ekipman türü oluşturulabilir:

```bash
export LABZIMMET_SEED_DEMO=true     # PowerShell: $env:LABZIMMET_SEED_DEMO = "true"
```

Kayıtlar zaten varsa tekrar oluşturulmaz. Bu seçenek kapalıyken hiçbir örnek veri eklenmez.

### 4. Uygulamayı açın

Uygulama varsayılan olarak **http://localhost:8080** adresinde çalışır.

1. `/ekipmanlar` sayfasındaki giriş formundan yönetici olarak giriş yapın.
2. `/yonetim` adresinde üniversite ve bölüm ekleyin, ardından ekipman ekleyin.
3. Öğrenci olarak kayıt olup bir rezervasyon talebi oluşturun; talebi yönetici hesabıyla onaylayıp teslim ve iade akışını deneyin.

### Veri konumları

| Veri | Konum |
|---|---|
| H2 veritabanı | `./data/labzimmet` (çalışma dizinine göre) |
| Yüklenen fotoğraflar | `uploads/equipment` (çalışma dizinine göre; `labzimmet.upload-dir` ile değiştirilebilir) |

Her iki konum da çalışma dizinine bağlıdır; uygulamayı farklı bir dizinden başlatırsanız farklı bir veritabanı ve fotoğraf klasörü kullanılır. Bu konumlar `.gitignore` ile depo dışında tutulur.

---

## Sayfalar ve Uç Noktalar

| Adres | Erişim | Açıklama |
|---|---|---|
| `/` | Herkes | Ana sayfa |
| `/ekipmanlar` | Herkes | Ekipman kataloğu, giriş / kayıt, rezervasyon talebi |
| `/rezervasyonlar` | Giriş yapmış kullanıcı | Rezervasyonlarım |
| `POST /rezervasyonlar` | Öğrenci | Rezervasyon talebi (anonim istek girişe yönlendirilir) |
| `POST /rezervasyonlar/{id}/duzenle` · `/iptal` | Öğrenci | Bekleyen talebi düzenleme / iptal |
| `/yonetim` | Yönetici | Talepler, aktif zimmetler, geçmiş |
| `/yonetim/ekipmanlar` · `/yonetim/ekipmanlar/yeni` | Yönetici | Envanter yönetimi |
| `/yonetim/api/**` | Yönetici | JSON API: üniversite, bölüm, ekipman, stok, fotoğraf yükleme |
| `GET /uploads/equipment/{dosya}` | Herkes | Ekipman fotoğrafları |

---

## Testler ve CI

```bash
./mvnw test          # Windows: .\mvnw.cmd test
```

Projede **57 otomatik test** bulunur; testler bellek içi H2 veritabanıyla çalışır, yerel verilere dokunmaz.

| Alan | Test sınıfları | Test sayısı |
|---|---|---|
| Yetkilendirme (rol, sahiplik, CSRF) | `SecurityAuthorizationIntegrationTest` | 8 |
| Güvenlik yapılandırması ve giriş | `SecurityConfigTests`, `HttpLoginSecurityTests` | 5 + 3 |
| Tarih bazlı müsaitlik, geciken cihaz, onay doğrulaması | `EquipmentAvailabilityIntegrationTests` | 10 |
| Eşzamanlılık ve zimmet güvenliği | `ReservationConcurrencyIntegrationTest`, `ReservationCheckoutSafetyTest`, `ReservationCheckoutIntegrationTest` | 3 + 3 + 2 |
| Diğer (repository, servis, kimlik doğrulama, yönetim sayfaları, yükleme hatası) | Çeşitli | 23 |
| **Toplam** | | **57** |

**Sürekli entegrasyon:** `.github/workflows/ci.yml`, `main` dalına yapılan her `push` ve Pull Request'te Java 25 (Temurin) üzerinde `./mvnw --batch-mode --no-transfer-progress test` komutunu çalıştırır.

---

## Proje Yapısı

```text
LabZimmet/
├── .github/workflows/ci.yml          # GitHub Actions test hattı
├── .mvn/wrapper/                     # Maven Wrapper
├── src/
│   ├── main/
│   │   ├── java/com/labzimmet/
│   │   │   ├── config/               # Güvenlik, yönetici oluşturma, demo veri
│   │   │   ├── controller/           # Sayfalar, form işlemleri, JSON API
│   │   │   ├── entity/               # JPA varlıkları
│   │   │   ├── repository/           # Spring Data JPA depoları
│   │   │   ├── service/              # İş kuralları
│   │   │   └── LabzimmetApplication.java
│   │   └── resources/
│   │       ├── templates/            # Thymeleaf şablonları
│   │       ├── static/               # CSS, JavaScript, görseller
│   │       └── application.properties
│   └── test/java/com/labzimmet/      # Birim ve entegrasyon testleri
├── mvnw · mvnw.cmd
└── pom.xml
```

---

## Geliştirme Süreci

- Her değişiklik ayrı bir dalda geliştirilir ve Pull Request ile `main` dalına alınır.
- Her Pull Request'te GitHub Actions testleri çalışır.
- Hata düzeltmeleri, ilgili davranışı doğrulayan regresyon testleriyle birlikte yapılır.

---

## Bilinen Sınırlamalar ve Yol Haritası

Bu proje akademik kapsamda geliştirilmiştir ve **üretim ortamı için ek güvenlik, kalıcılık ve operasyon doğrulaması gerektirir.**

**Bilinen sınırlamalar**

- Veritabanı dosya tabanlı H2'dir; şema `ddl-auto=update` ile yönetilir, migration aracı yoktur.
- Onaylanıp teslim alınmayan ya da süresi dolan rezervasyonlar için yönetici tarafında iptal akışı yoktur.
- E-posta veya uygulama içi bildirim yoktur.
- Başarısız giriş denemeleri için hız sınırlaması yoktur.
- Öğrenci talepleri için tekrar / azami süre sınırı ve ret nedeni kaydı yoktur.
- Ekipman bakım / arıza durumu takip edilmez.
- Fotoğraf doğrulaması dosya imzasına dayanır; görüntü yeniden kodlanmaz.
- Tarih hesapları sunucunun saat dilimine göre yapılır.

**Planlanan iyileştirmeler**

- Flyway ile veritabanı migrasyonları ve PostgreSQL profili
- Docker ile tek komutla çalıştırma
- Rezervasyon durumu değişikliklerinde bildirim
- Cihaz durumu (bakım / arıza) takibi
- Ret nedeni ve talep sınırları
- Öğrenciden yöneticiye uçtan uca senaryo testi

---

## Lisans

Bu depo için henüz bir lisans belirlenmemiştir.

---

## Yazar

**Abdullah Esmail** — Bilgisayar Mühendisliği öğrencisi, Isparta Uygulamalı Bilimler Üniversitesi

GitHub: [@abdullahesmail-dev](https://github.com/abdullahesmail-dev)



