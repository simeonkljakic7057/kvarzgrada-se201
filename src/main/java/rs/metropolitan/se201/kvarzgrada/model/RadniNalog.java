package rs.metropolitan.se201.kvarzgrada.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RadniNalog {
    private int id;
    private int kvarId;
    private int majstorId;
    private int upravnikId;
    private StatusKvara status;
    private BigDecimal procenjeniTrosak;
    private BigDecimal stvarniTrosak;
    private LocalDateTime datumKreiranja;
    private LocalDateTime datumZavrsetka;
    private String napomena;

    public RadniNalog() {
        this.status = StatusKvara.DODELJEN;
        this.procenjeniTrosak = BigDecimal.ZERO;
        this.stvarniTrosak = BigDecimal.ZERO;
        this.datumKreiranja = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKvarId() { return kvarId; }
    public void setKvarId(int kvarId) { this.kvarId = kvarId; }
    public int getMajstorId() { return majstorId; }
    public void setMajstorId(int majstorId) { this.majstorId = majstorId; }
    public int getUpravnikId() { return upravnikId; }
    public void setUpravnikId(int upravnikId) { this.upravnikId = upravnikId; }
    public StatusKvara getStatus() { return status; }
    public void setStatus(StatusKvara status) { this.status = status; }
    public BigDecimal getProcenjeniTrosak() { return procenjeniTrosak; }
    public void setProcenjeniTrosak(BigDecimal procenjeniTrosak) { this.procenjeniTrosak = procenjeniTrosak; }
    public BigDecimal getStvarniTrosak() { return stvarniTrosak; }
    public void setStvarniTrosak(BigDecimal stvarniTrosak) { this.stvarniTrosak = stvarniTrosak; }
    public LocalDateTime getDatumKreiranja() { return datumKreiranja; }
    public void setDatumKreiranja(LocalDateTime datumKreiranja) { this.datumKreiranja = datumKreiranja; }
    public LocalDateTime getDatumZavrsetka() { return datumZavrsetka; }
    public void setDatumZavrsetka(LocalDateTime datumZavrsetka) { this.datumZavrsetka = datumZavrsetka; }
    public String getNapomena() { return napomena; }
    public void setNapomena(String napomena) { this.napomena = napomena; }
}
