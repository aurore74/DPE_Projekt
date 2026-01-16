// Autor: Lorenz Schreyer (los5649)

package model;

import io.smallrye.common.constraint.NotNull;
import jakarta.persistence.*;

import java.util.Random;

@Entity
@Table(name = "fahrzeugpapiere")
public class Fahrzeugpapier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marke;
    private String modell;
    private String fahrgestellnummer;

    private Boolean hauptuntersuchung;

    private Boolean zugelassen;

    public Fahrzeugpapier() {}

    public Fahrzeugpapier(String pdf) {
        this.marke = "BeispielMarke";
        this.modell = "BeispielModell";
        this.fahrgestellnummer = "1234567890";
        this.hauptuntersuchung = Math.random() < 0.4;
        this.zugelassen = Math.random() < 0.4;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModell() {
        return modell;
    }

    public void setModell(String modell) {
        this.modell = modell;
    }

    public String getFahrgestellnummer() {
        return fahrgestellnummer;
    }

    public void setFahrgestellnummer(String fahrgestellnummer) {
        this.fahrgestellnummer = fahrgestellnummer;
    }

    public String getMarke() {
        return marke;
    }

    public void setMarke(String marke) {
        this.marke = marke;
    }

    public Boolean getHauptuntersuchung() {
        return hauptuntersuchung;
    }

    public void setHauptuntersuchung(Boolean hauptuntersuchung) {
        this.hauptuntersuchung = hauptuntersuchung;
    }

    public Boolean getZugelassen() {
        return zugelassen;
    }

    public void setZugelassen(Boolean zugelassen) {
        this.zugelassen = zugelassen;
    }
}
