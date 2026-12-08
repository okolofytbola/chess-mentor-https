package com.example.demo.service;

import com.example.demo.model.MoveModel;
import java.util.List;

public interface MoveService {
    List<MoveModel> findAll();
    List<MoveModel> findAll(int page, int size);
    MoveModel findById(int id);
    List<MoveModel> findByMoveNotation(String notation);
    MoveModel addMove(MoveModel move);
    MoveModel updateMove(MoveModel move);
    void deleteMove(int id);
}