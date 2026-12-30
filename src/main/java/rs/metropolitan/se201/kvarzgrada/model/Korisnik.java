package rs.metropolitan.se201.kvarzgrada.model;

import java.time.LocalDateTime;

public class Korisnik {
    private int id;
    private String ime;
    private String prezime;
    private String email;
    private String lozinkaHash;
    private String lozinkaSo;
    private Uloga uloga;
    private String telefon;
    private Integer zgradaId;
    private String brojStana;
    private KategorijaKvara specijalnost;
    private int neuspesnePrijave;
    private LocalDateTime zakljucanDo;

    public Korisnik() {}

    public Korisnik(String ime, String prezime, String email, Uloga uloga,
                    String telefon, Integer zgradaId, String brojStana, KategorijaKvara specijalnost) {
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.uloga = uloga;
        this.telefon = telefon;
        this.zgradaId = zgradaId;
        this.brojStana = brojStana;
        this.specijalnost = specijalnost;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }
    public String getPrezime() { return prezime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLozinkaHash() { return lozinkaHash; }
    public void setLozinkaHash(String lozinkaHash) { this.lozinkaHash = lozinkaHash; }
    public String getLozinkaSo() { return lozinkaSo; }
    public void setLozinkaSo(String lozinkaSo) { this.lozinkaSo = lozinkaSo; }
    public Uloga getUloga() { return uloga; }
    public void setUloga(Uloga uloga) { this.uloga = uloga; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public Integer getZgradaId() { return zgradaId; }
    public void setZgradaId(Integer zgradaId) { this.zgradaId = zgradaId; }
    public String getBrojStana() { return brojStana; }
    public void setBrojStana(String brojStana) { this.brojStana = brojStana; }
    public KategorijaKvara getSpecijalnost() { return specijalnost; }
    public void setSpecijalnost(KategorijaKvara specijalnost) { this.specijalnost = specijalnost; }
    public int getNeuspesnePrijave() { return neuspesnePrijave; }
    public void setNeuspesnePrijave(int neuspesnePrijave) { this.neuspesnePrijave = neuspesnePrijave; }
    public LocalDateTime getZakljucanDo() { return zakljucanDo; }
    public void setZakljucanDo(LocalDateTime zakljucanDo) { this.zakljucanDo = zakljucanDo; }
}
