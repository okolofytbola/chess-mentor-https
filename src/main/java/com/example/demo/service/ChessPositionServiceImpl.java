package com.example.demo.service;

import com.example.demo.model.ChessPositionModel;
import com.example.demo.repository.ChessPositionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChessPositionServiceImpl implements ChessPositionService {
    private final ChessPositionRepository positionRepository;

    public ChessPositionServiceImpl(ChessPositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    @Override
    public List<ChessPositionModel> findAll() {
        return positionRepository.findAll();
    }

    @Override
    public List<ChessPositionModel> findAll(int page, int size) {
        return positionRepository.findAll();
    }

    @Override
    public ChessPositionModel findById(int id) {
        return positionRepository.findById(id).orElse(null);
    }

    @Override
    public List<ChessPositionModel> findByFenNotation(String fen) {
        return positionRepository.findByFenNotationContainingIgnoreCase(fen);
    }

    @Override
    public ChessPositionModel addPosition(ChessPositionModel position) {
        return positionRepository.save(position);
    }

    @Override
    public ChessPositionModel updatePosition(ChessPositionModel position) {
        return positionRepository.save(position);
    }

    @Override
    public void deletePosition(int id) {
        positionRepository.deleteById(id);
    }
}