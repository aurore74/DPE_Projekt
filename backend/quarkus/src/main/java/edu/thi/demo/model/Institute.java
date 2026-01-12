package edu.thi.demo.model;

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

}
