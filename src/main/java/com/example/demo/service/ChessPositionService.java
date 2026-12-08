package com.example.demo.service;

import com.example.demo.model.ChessPositionModel;
import java.util.List;

public interface ChessPositionService {
    List<ChessPositionModel> findAll();
    List<ChessPositionModel> findAll(int page, int size);
    ChessPositionModel findById(int id);
    List<ChessPositionModel> findByFenNotation(String fen);
    ChessPositionModel addPosition(ChessPositionModel position);
    ChessPositionModel updatePosition(ChessPositionModel position);
    void deletePosition(int id);
}