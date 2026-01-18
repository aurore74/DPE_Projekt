package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "thi_institutes")
@XmlRootElement
public class Institute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mailAddress;
    private String name;

    public String getMailAddress() {
        return mailAddress;
    }

    public void setMailAddress(String mailAddress) {
        this.mailAddress = mailAddress;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
