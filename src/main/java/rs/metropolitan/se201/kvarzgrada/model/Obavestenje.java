package rs.metropolitan.se201.kvarzgrada.model;

import java.time.LocalDateTime;

public class Obavestenje {
    private int id;
    private int korisnikId;
    private Integer kvarId;
    private String poruka;
    private boolean procitano;
    private LocalDateTime datumKreiranja;

    public Obavestenje() {
        this.datumKreiranja = LocalDateTime.now();
    }

    public Obavestenje(int korisnikId, Integer kvarId, String poruka) {
        this.korisnikId = korisnikId;
        this.kvarId = kvarId;
        this.poruka = poruka;
        this.procitano = false;
        this.datumKreiranja = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKorisnikId() { return korisnikId; }
    public void setKorisnikId(int korisnikId) { this.korisnikId = korisnikId; }
    public Integer getKvarId() { return kvarId; }
    public void setKvarId(Integer kvarId) { this.kvarId = kvarId; }
    public String getPoruka() { return poruka; }
    public void setPoruka(String poruka) { this.poruka = poruka; }
    public boolean isProcitano() { return procitano; }
    public void setProcitano(boolean procitano) { this.procitano = procitano; }
    public LocalDateTime getDatumKreiranja() { return datumKreiranja; }
    public void setDatumKreiranja(LocalDateTime datumKreiranja) { this.datumKreiranja = datumKreiranja; }
}
