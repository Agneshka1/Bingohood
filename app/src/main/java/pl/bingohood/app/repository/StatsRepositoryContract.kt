package pl.bingohood.app.repository

import kotlinx.coroutines.flow.StateFlow
import pl.bingohood.app.model.PlayerStats

interface StatsRepositoryContract {
    val playerStats: StateFlow<PlayerStats>
}