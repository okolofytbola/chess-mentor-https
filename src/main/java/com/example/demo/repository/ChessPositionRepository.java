package com.example.demo.repository;

import com.example.demo.model.ChessPositionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChessPositionRepository extends JpaRepository<ChessPositionModel, Integer> {
    List<ChessPositionModel> findByFenNotationContainingIgnoreCase(String fen);
}