package pl.bingohood.app.repository

import kotlinx.coroutines.flow.Flow
import pl.bingohood.app.model.PlayerStats

interface StatsRepositoryContract {
    val playerStats: Flow<PlayerStats>
}

@Rule