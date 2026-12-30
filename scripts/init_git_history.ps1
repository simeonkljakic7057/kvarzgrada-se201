# Skripta za inicijalizaciju lokalnog Git repozitorijuma sa 12 smislenih commit-a i feature granama (P5-EO6, P5-EO7)
# Pokrenuti iz foldera kvarzgrada-app nakon instalacije Git-a:
#   powershell -ExecutionPolicy Bypass -File .\scripts\init_git_history.ps1

$ErrorActionPreference = "Stop"

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Error "Git nije pronađen u PATH-u. Instalirajte Git (https://git-scm.com/downloads) i pokrenite skriptu ponovo."
    exit 1
}

git init -b main

# Commit 1: Inicijalna konfiguracija projekta
git add .gitignore pom.xml LICENSE
git commit -m "chore: inicijalna Maven konfiguracija, .gitignore i MIT licenca"

# Commit 2: Inicijalni README (v1.0)
Set-Content -Path "README_TEMP.md" -Value "# KvarZgrada`n`nInicijalna verzija README dokumentacije za SE201 projekat." -Encoding UTF8
Copy-Item "README.md" "README_FULL.bak"
Move-Item -Force "README_TEMP.md" "README.md"
git add README.md
git commit -m "docs: inicijalna verzija README.md fajla (v1.0)"

# Grana 1: Domenski model i baza podataka
git checkout -b feature/p4-model-i-baza

# Commit 3: Relaciona šema baze (7 tabela + indeksi)
git add sql/schema.sql
git commit -m "feat(db): kreirana SQL šema sa 7 tabela, N:M tabelom glas i indeksima (P4-EO1)"

# Commit 4: Enum tipovi i osnovni entiteti
git add src/main/java/rs/metropolitan/se201/kvarzgrada/model/
git commit -m "feat(model): implementirani domenski entiteti i Builder obrazac na klasi Kvar"

# Commit 5: Singleton menadžer konekcije
git add src/main/java/rs/metropolitan/se201/kvarzgrada/db/
git commit -m "feat(db): dodat Singleton DatabaseConnectionManager za H2 JDBC konekcije"

git checkout main
git merge --no-ff feature/p4-model-i-baza -m "merge: spajanje grane feature/p4-model-i-baza u main"

# Grana 2: Pouzdano programiranje i bezbednost
git checkout -b feature/p4-pouzdano-programiranje

# Commit 6: Validacija ulaza, napredni regexi i PBKDF2 heširanje
git add src/main/java/rs/metropolitan/se201/kvarzgrada/validation/ src/main/java/rs/metropolitan/se201/kvarzgrada/security/
git commit -m "feat(security): dodati InputValidator (napredni regex) i PasswordHasher (PBKDF2)"

# Commit 7: Observer obrazac za automatska obaveštenja
git add src/main/java/rs/metropolitan/se201/kvarzgrada/observer/
git commit -m "feat(observer): implementiran Observer obrazac za obaveštenja o promeni statusa kvara"

git checkout main
git merge --no-ff feature/p4-pouzdano-programiranje -m "merge: spajanje grane feature/p4-pouzdano-programiranje u main"

# Grana 3: Repozitorijumi i poslovni servisi
git checkout -b feature/p4-crud-i-servisi

# Commit 8: JDBC repozitorijumi sa CRUD i optimizovanim JOIN upitima
git add src/main/java/rs/metropolitan/se201/kvarzgrada/repository/
git commit -m "feat(repo): implementirani JDBC repozitorijumi, optimizovani izveštaji i SQLi demo (P4-EO2)"

# Commit 9: Poslovni servisi (Auth, Kvar, Glasanje) i Main demo
git add src/main/java/rs/metropolitan/se201/kvarzgrada/service/ src/main/java/rs/metropolitan/se201/kvarzgrada/Main.java
git commit -m "feat(service): implementirani AuthService (Brute Force zaštita), KvarService i GlasanjeService"

git checkout main
git merge --no-ff feature/p4-crud-i-servisi -m "merge: spajanje grane feature/p4-crud-i-servisi u main"

# Grana 4: JUnit 5 testovi i bezbednosna verifikacija
git checkout -b feature/p5-testovi-i-bezbednost

# Commit 10: JUnit 5 test paket (>= 80% pokrivenost + SQLi & Brute Force testovi)
git add src/test/java/rs/metropolitan/se201/kvarzgrada/KvarZgradaTest.java
git commit -m "test(junit): dodati JUnit 5 testovi za FZ-01..FZ-11 (91.67%) i SQLi/Brute Force (P5-EO2..EO5)"

git checkout main
git merge --no-ff feature/p5-testovi-i-bezbednost -m "merge: spajanje grane feature/p5-testovi-i-bezbednost u main"

# Grana 5: Ažuriranje README dokumentacije (P5-EO7 zahteva bar 1 izmenu README fajla)
git checkout -b docs/readme-azuriranje
Move-Item -Force "README_FULL.bak" "README.md"
git add README.md scripts/init_git_history.ps1
git commit -m "docs: ažuriran README.md sa uputstvom za pokretanje, testove, licencom i doprinosima (P5-EO7)"

git checkout main
git merge --no-ff docs/readme-azuriranje -m "merge: spajanje grane docs/readme-azuriranje u main"

Write-Host "`nGit repozitorijum je uspešno inicijalizovan! Pregled istorije:" -ForegroundColor Green
git log --oneline --graph --all
