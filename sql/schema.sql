-- SE201 Projektni zadatak - Tema #24: Sistem za prijavu kvarova u stambenoj zgradi (KvarZgrada)
-- P4-EO1: Relaciona šema baze podataka (7 tabela, uključujući N:M vezu glasanje <-> korisnik kroz tabelu glas)

CREATE TABLE IF NOT EXISTS zgrada (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sifra_zgrade VARCHAR(20) NOT NULL UNIQUE,
    naziv VARCHAR(120) NOT NULL,
    adresa VARCHAR(200) NOT NULL,
    grad VARCHAR(80) NOT NULL,
    fond_rsd DECIMAL(12, 2) NOT NULL DEFAULT 0.00
);

CREATE TABLE IF NOT EXISTS korisnik (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ime VARCHAR(60) NOT NULL,
    prezime VARCHAR(60) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    lozinka_hash VARCHAR(256) NOT NULL,
    lozinka_so VARCHAR(64) NOT NULL,
    uloga VARCHAR(20) NOT NULL,
    telefon VARCHAR(25) NOT NULL,
    zgrada_id INT,
    broj_stana VARCHAR(15),
    specijalnost VARCHAR(30),
    neuspesne_prijave INT NOT NULL DEFAULT 0,
    zakljucan_do TIMESTAMP NULL,
    CONSTRAINT fk_korisnik_zgrada FOREIGN KEY (zgrada_id) REFERENCES zgrada(id)
);

CREATE TABLE IF NOT EXISTS kvar (
    id INT AUTO_INCREMENT PRIMARY KEY,
    zgrada_id INT NOT NULL,
    prijavio_korisnik_id INT NOT NULL,
    naslov VARCHAR(150) NOT NULL,
    opis VARCHAR(1000) NOT NULL,
    kategorija VARCHAR(30) NOT NULL,
    hitnost VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PRIJAVLJEN',
    lokacija VARCHAR(100) NOT NULL,
    datum_prijave TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kvar_zgrada FOREIGN KEY (zgrada_id) REFERENCES zgrada(id),
    CONSTRAINT fk_kvar_korisnik FOREIGN KEY (prijavio_korisnik_id) REFERENCES korisnik(id)
);

CREATE TABLE IF NOT EXISTS radni_nalog (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kvar_id INT NOT NULL,
    majstor_id INT NOT NULL,
    upravnik_id INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DODELJEN',
    procenjeni_trosak DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    stvarni_trosak DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    datum_kreiranja TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    datum_zavrsetka TIMESTAMP NULL,
    napomena VARCHAR(500),
    CONSTRAINT fk_nalog_kvar FOREIGN KEY (kvar_id) REFERENCES kvar(id),
    CONSTRAINT fk_nalog_majstor FOREIGN KEY (majstor_id) REFERENCES korisnik(id),
    CONSTRAINT fk_nalog_upravnik FOREIGN KEY (upravnik_id) REFERENCES korisnik(id)
);

CREATE TABLE IF NOT EXISTS glasanje (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kvar_id INT NOT NULL,
    zgrada_id INT NOT NULL,
    predlog VARCHAR(300) NOT NULL,
    procenjeni_iznos DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OTVORENO',
    datum_otvaranja TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    datum_zatvaranja TIMESTAMP NULL,
    CONSTRAINT fk_glasanje_kvar FOREIGN KEY (kvar_id) REFERENCES kvar(id),
    CONSTRAINT fk_glasanje_zgrada FOREIGN KEY (zgrada_id) REFERENCES zgrada(id)
);

-- N:M veza izmedju tabela glasanje i korisnik (stanar moze glasati najvise jednom po glasanju)
CREATE TABLE IF NOT EXISTS glas (
    glasanje_id INT NOT NULL,
    korisnik_id INT NOT NULL,
    glas_za BOOLEAN NOT NULL,
    datum_glasa TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (glasanje_id, korisnik_id),
    CONSTRAINT fk_glas_glasanje FOREIGN KEY (glasanje_id) REFERENCES glasanje(id),
    CONSTRAINT fk_glas_korisnik FOREIGN KEY (korisnik_id) REFERENCES korisnik(id)
);

CREATE TABLE IF NOT EXISTS obavestenje (
    id INT AUTO_INCREMENT PRIMARY KEY,
    korisnik_id INT NOT NULL,
    kvar_id INT,
    poruka VARCHAR(400) NOT NULL,
    procitano BOOLEAN NOT NULL DEFAULT FALSE,
    datum_kreiranja TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_obavestenje_korisnik FOREIGN KEY (korisnik_id) REFERENCES korisnik(id),
    CONSTRAINT fk_obavestenje_kvar FOREIGN KEY (kvar_id) REFERENCES kvar(id)
);

-- Optimizacija upita: kompozitni i jednokološki indeksi (P4-EO2)
CREATE INDEX IF NOT EXISTS idx_kvar_zgrada_status ON kvar (zgrada_id, status);
CREATE INDEX IF NOT EXISTS idx_kvar_kategorija ON kvar (kategorija);
CREATE INDEX IF NOT EXISTS idx_nalog_majstor_status ON radni_nalog (majstor_id, status);
CREATE INDEX IF NOT EXISTS idx_korisnik_zgrada_uloga ON korisnik (zgrada_id, uloga);
CREATE INDEX IF NOT EXISTS idx_obavestenje_korisnik ON obavestenje (korisnik_id, procitano);
