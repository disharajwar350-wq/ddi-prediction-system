package com.ddi.service;

import com.ddi.entity.Drug;
import com.ddi.entity.Interaction;
import com.ddi.repository.DrugRepository;
import com.ddi.repository.InteractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DrugService {

    @Autowired
    private DrugRepository drugRepo;

    @Autowired
    private InteractionRepository interactionRepo;

    @Autowired
    private MLPredictionService mlService;

    // ─────────────────────────────────────
    // Get all drugs
    // ─────────────────────────────────────
    public List<Drug> getAllDrugs() {
        return drugRepo.findAll();
    }

    // ─────────────────────────────────────
    // Get ALL interactions (use sparingly)
    // ─────────────────────────────────────
    public List<Interaction> getAllInteractions() {
        return interactionRepo.findAll();
    }

    // ─────────────────────────────────────
    // Get only latest 10 interactions
    // ─────────────────────────────────────
    public List<Interaction> getRecentInteractions() {
        return interactionRepo.findTop10ByOrderByIdDesc();
    }

    // ─────────────────────────────────────
    // Count total interactions (no loading)
    // ─────────────────────────────────────
    public long countInteractions() {
        return interactionRepo.count();
    }

    // ─────────────────────────────────────
    // Delete an interaction by ID
    // ─────────────────────────────────────
    public void deleteInteraction(Long id) {
        interactionRepo.deleteById(id);
    }

    // ─────────────────────────────────────
    // Predict interaction (3-tier pipeline)
    // ─────────────────────────────────────
    public Interaction predict(Long drug1Id, Long drug2Id) {
        Drug d1 = drugRepo.findById(drug1Id).orElseThrow();
        Drug d2 = drugRepo.findById(drug2Id).orElseThrow();

        String severity;
        String description;

        // Tier 1 + Tier 2: try Python Flask API
        MLPredictionService.MLResult r = mlService.predict(
                d1.getName(), d2.getName());

        if (r != null
                && r.getSeverity() != null
                && !r.getSeverity().isEmpty()) {
            // Flask API responded successfully
            severity    = r.getSeverity();
            description = r.getMethod()
                    + " | Confidence: "
                    + r.getConfidence() + "%";
        } else {
            // Tier 3: Java rule-based fallback
            severity    = predictByRules(d1, d2);
            description = "Rule-Based Fallback";
        }

        Interaction i = new Interaction();
        i.setDrug1(d1);
        i.setDrug2(d2);
        i.setSeverity(severity);
        i.setDescription(description);

        return interactionRepo.save(i);
    }

    // ─────────────────────────────────────
    // Tier 3: Rule-based fallback
    // ─────────────────────────────────────
    private String predictByRules(Drug d1, Drug d2) {
        double mw1 = d1.getMolWeight() != null ? d1.getMolWeight() : 0;
        double mw2 = d2.getMolWeight() != null ? d2.getMolWeight() : 0;
        String g1  = d1.getDrugGroups() != null ? d1.getDrugGroups() : "";
        String g2  = d2.getDrugGroups() != null ? d2.getDrugGroups() : "";

        if ((mw1 > 500 && mw2 > 500)
                || g1.contains("withdrawn")
                || g2.contains("withdrawn"))
            return "HIGH";
        if (mw1 > 300 || mw2 > 300)
            return "MODERATE";
        return "LOW";
    }
}