package rs.metropolitan.se201.kvarzgrada.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Glasanje {
    private int id;
    private int kvarId;
    private int zgradaId;
    private String predlog;
    private BigDecimal procenjeniIznos;
    private String status; // OTVORENO, ODOBRENO, ODBIJENO
    private LocalDateTime datumOtvaranja;
    private LocalDateTime datumZatvaranja;

    public Glasanje() {
        this.status = "OTVORENO";
        this.datumOtvaranja = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKvarId() { return kvarId; }
    public void setKvarId(int kvarId) { this.kvarId = kvarId; }
    public int getZgradaId() { return zgradaId; }
    public void setZgradaId(int zgradaId) { this.zgradaId = zgradaId; }
    public String getPredlog() { return predlog; }
    public void setPredlog(String predlog) { this.predlog = predlog; }
    public BigDecimal getProcenjeniIznos() { return procenjeniIznos; }
    public void setProcenjeniIznos(BigDecimal procenjeniIznos) { this.procenjeniIznos = procenjeniIznos; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getDatumOtvaranja() { return datumOtvaranja; }
    public void setDatumOtvaranja(LocalDateTime datumOtvaranja) { this.datumOtvaranja = datumOtvaranja; }
    public LocalDateTime getDatumZatvaranja() { return datumZatvaranja; }
    public void setDatumZatvaranja(LocalDateTime datumZatvaranja) { this.datumZatvaranja = datumZatvaranja; }
}
