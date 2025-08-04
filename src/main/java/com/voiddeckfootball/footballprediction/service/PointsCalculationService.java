package com.voiddeckfootball.footballprediction.service;

import com.voiddeckfootball.footballprediction.entity.Game;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PointsCalculationService {

    public void calculatePointsForGame(Game game) {
        // TODO: Implement points calculation logic
        // This will be implemented in the next phase
        throw new UnsupportedOperationException("Points calculation not yet implemented");
    }
}