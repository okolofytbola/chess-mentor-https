package com.example.demo.service;

import com.example.demo.model.MoveModel;
import com.example.demo.repository.MoveRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MoveServiceImpl implements MoveService {
    private final MoveRepository moveRepository;

    public MoveServiceImpl(MoveRepository moveRepository) {
        this.moveRepository = moveRepository;
    }

    @Override
    public List<MoveModel> findAll() {
        return moveRepository.findAll();
    }

    @Override
    public List<MoveModel> findAll(int page, int size) {
        return moveRepository.findAll();
    }

    @Override
    public MoveModel findById(int id) {
        return moveRepository.findById(id).orElse(null);
    }

    @Override
    public List<MoveModel> findByMoveNotation(String notation) {
        return moveRepository.findByMoveNotationContainingIgnoreCase(notation);
    }

    @Override
    public MoveModel addMove(MoveModel move) {
        return moveRepository.save(move);
    }

    @Override
    public MoveModel updateMove(MoveModel move) {
        return moveRepository.save(move);
    }

    @Override
    public void deleteMove(int id) {
        moveRepository.deleteById(id);
    }
}