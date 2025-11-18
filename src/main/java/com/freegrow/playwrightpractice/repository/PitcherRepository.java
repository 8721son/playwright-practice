package com.freegrow.playwrightpractice.repository;

import com.freegrow.playwrightpractice.entity.Pitcher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PitcherRepository extends JpaRepository<Pitcher, Long> {
}