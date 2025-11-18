package com.freegrow.playwrightpractice.repository;

import com.freegrow.playwrightpractice.entity.Batter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatterRepository extends JpaRepository<Batter, Long> {
}