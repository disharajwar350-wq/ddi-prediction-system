package com.ddi.entity;

import javax.persistence.*;

@Entity
@Table(name = "drug")
public class Drug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drugbank_id")
    private String drugbankId;

    private String name;

    @Column(name = "drug_groups")
    private String drugGroups;

    private String formula;

    @Column(name = "mol_weight")
    private Double molWeight;

    @Column(name = "smiles", length = 5000)
    private String smiles;

    // ── Constructors ──────────────────────────────────────────────
    public Drug() {}

    // ── Getters & Setters ─────────────────────────────────────────
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getDrugbankId() {
        return drugbankId;
    }
    public void setDrugbankId(String v) {
        this.drugbankId = v;
    }

    public String getName() {
        return name;
    }
    public void setName(String v) {
        this.name = v;
    }

    public String getDrugGroups() {
        return drugGroups;
    }
    public void setDrugGroups(String v) {
        this.drugGroups = v;
    }

    public String getFormula() {
        return formula;
    }
    public void setFormula(String v) {
        this.formula = v;
    }

    public Double getMolWeight() {
        return molWeight;
    }
    public void setMolWeight(Double v) {
        this.molWeight = v;
    }

    public String getSmiles() {
        return smiles;
    }
    public void setSmiles(String smiles) {
        this.smiles = smiles;
    }

    // ── toString ──────────────────────────────────────────────────
    @Override
    public String toString() {
        return "Drug{id=" + id + ", name='" + name + "', drugbankId='" + drugbankId + "'}";
    }
}