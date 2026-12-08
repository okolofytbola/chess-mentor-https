package com.example.demo.repository;

import com.example.demo.model.MoveModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MoveRepository extends JpaRepository<MoveModel, Integer> {
    List<MoveModel> findByMoveNotationContainingIgnoreCase(String notation);
}