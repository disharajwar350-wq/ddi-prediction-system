package com.ddi;

import com.ddi.entity.Drug;
import com.ddi.entity.Interaction;
import com.ddi.repository.DrugRepository;
import com.ddi.repository.InteractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private DrugRepository drugRepository;

    @Autowired
    private InteractionRepository interactionRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println(
            "=== DataLoader: Skipping — data loaded via SQL. ===");
    }
}