package com.ddi.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interaction")
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "drug1_id")
    private Drug drug1;

    @ManyToOne
    @JoinColumn(name = "drug2_id")
    private Drug drug2;

    private String severity;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Interaction() {}

    public Long getId()                            { return id; }
    public void setId(Long id)                     { this.id = id; }

    public Drug getDrug1()                         { return drug1; }
    public void setDrug1(Drug drug1)               { this.drug1 = drug1; }

    public Drug getDrug2()                         { return drug2; }
    public void setDrug2(Drug drug2)               { this.drug2 = drug2; }

    public String getSeverity()                    { return severity; }
    public void setSeverity(String severity)       { this.severity = severity; }

    public String getDescription()                 { return description; }
    public void setDescription(String d)           { this.description = d; }

    public LocalDateTime getCreatedAt()            { return createdAt; }
    public void setCreatedAt(LocalDateTime t)      { this.createdAt = t; }
}