package rs.metropolitan.se201.kvarzgrada.model;

import java.time.LocalDateTime;

/**
 * Entitet Kvar sa implementiranim Builder šablonom dizajna (P4-EO5).
 */
public class Kvar {
    private int id;
    private int zgradaId;
    private int prijavioKorisnikId;
    private String naslov;
    private String opis;
    private KategorijaKvara kategorija;
    private Hitnost hitnost;
    private StatusKvara status;
    private String lokacija;
    private LocalDateTime datumPrijave;

    public Kvar() {
        this.status = StatusKvara.PRIJAVLJEN;
        this.datumPrijave = LocalDateTime.now();
    }

    private Kvar(Builder builder) {
        this.id = builder.id;
        this.zgradaId = builder.zgradaId;
        this.prijavioKorisnikId = builder.prijavioKorisnikId;
        this.naslov = builder.naslov;
        this.opis = builder.opis;
        this.kategorija = builder.kategorija;
        this.hitnost = builder.hitnost;
        this.status = builder.status != null ? builder.status : StatusKvara.PRIJAVLJEN;
        this.lokacija = builder.lokacija;
        this.datumPrijave = builder.datumPrijave != null ? builder.datumPrijave : LocalDateTime.now();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int id;
        private int zgradaId;
        private int prijavioKorisnikId;
        private String naslov;
        private String opis;
        private KategorijaKvara kategorija = KategorijaKvara.OSTALO;
        private Hitnost hitnost = Hitnost.SREDNJA;
        private StatusKvara status = StatusKvara.PRIJAVLJEN;
        private String lokacija;
        private LocalDateTime datumPrijave;

        public Builder id(int id) { this.id = id; return this; }
        public Builder zgradaId(int zgradaId) { this.zgradaId = zgradaId; return this; }
        public Builder prijavioKorisnikId(int prijavioKorisnikId) { this.prijavioKorisnikId = prijavioKorisnikId; return this; }
        public Builder naslov(String naslov) { this.naslov = naslov; return this; }
        public Builder opis(String opis) { this.opis = opis; return this; }
        public Builder kategorija(KategorijaKvara kategorija) { this.kategorija = kategorija; return this; }
        public Builder hitnost(Hitnost hitnost) { this.hitnost = hitnost; return this; }
        public Builder status(StatusKvara status) { this.status = status; return this; }
        public Builder lokacija(String lokacija) { this.lokacija = lokacija; return this; }
        public Builder datumPrijave(LocalDateTime datumPrijave) { this.datumPrijave = datumPrijave; return this; }

        public Kvar build() {
            return new Kvar(this);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getZgradaId() { return zgradaId; }
    public void setZgradaId(int zgradaId) { this.zgradaId = zgradaId; }
    public int getPrijavioKorisnikId() { return prijavioKorisnikId; }
    public void setPrijavioKorisnikId(int prijavioKorisnikId) { this.prijavioKorisnikId = prijavioKorisnikId; }
    public String getNaslov() { return naslov; }
    public void setNaslov(String naslov) { this.naslov = naslov; }
    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }
    public KategorijaKvara getKategorija() { return kategorija; }
    public void setKategorija(KategorijaKvara kategorija) { this.kategorija = kategorija; }
    public Hitnost getHitnost() { return hitnost; }
    public void setHitnost(Hitnost hitnost) { this.hitnost = hitnost; }
    public StatusKvara getStatus() { return status; }
    public void setStatus(StatusKvara status) { this.status = status; }
    public String getLokacija() { return lokacija; }
    public void setLokacija(String lokacija) { this.lokacija = lokacija; }
    public LocalDateTime getDatumPrijave() { return datumPrijave; }
    public void setDatumPrijave(LocalDateTime datumPrijave) { this.datumPrijave = datumPrijave; }
}
