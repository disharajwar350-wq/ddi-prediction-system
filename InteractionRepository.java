package com.ddi.repository;

import com.ddi.entity.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findTop10ByOrderByIdDesc();
}