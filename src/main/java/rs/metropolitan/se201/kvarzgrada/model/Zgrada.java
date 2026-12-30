package rs.metropolitan.se201.kvarzgrada.model;

import java.math.BigDecimal;

public class Zgrada {
    private int id;
    private String sifraZgrade;
    private String naziv;
    private String adresa;
    private String grad;
    private BigDecimal fondRsd;

    public Zgrada() {
        this.fondRsd = BigDecimal.ZERO;
    }

    public Zgrada(String sifraZgrade, String naziv, String adresa, String grad, BigDecimal fondRsd) {
        this.sifraZgrade = sifraZgrade;
        this.naziv = naziv;
        this.adresa = adresa;
        this.grad = grad;
        this.fondRsd = fondRsd != null ? fondRsd : BigDecimal.ZERO;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSifraZgrade() { return sifraZgrade; }
    public void setSifraZgrade(String sifraZgrade) { this.sifraZgrade = sifraZgrade; }
    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }
    public String getAdresa() { return adresa; }
    public void setAdresa(String adresa) { this.adresa = adresa; }
    public String getGrad() { return grad; }
    public void setGrad(String grad) { this.grad = grad; }
    public BigDecimal getFondRsd() { return fondRsd; }
    public void setFondRsd(BigDecimal fondRsd) { this.fondRsd = fondRsd; }
}
