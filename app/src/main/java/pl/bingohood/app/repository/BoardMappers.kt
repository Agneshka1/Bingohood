package pl.bingohood.app.repository

import pl.bingohood.app.dto.ExpirationDto
import pl.bingohood.app.dto.PlaceDto
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity
import pl.bingohood.app.entity.BoardWithPlaces
import pl.bingohood.app.model.Board
import pl.bingohood.app.model.BoardPlace

fun PlaceDto.toEntity(boardDate: String, positionIndex: Int) : BoardPlaceEntity {
    return BoardPlaceEntity(
        boardDate = boardDate,
        positionIndex = positionIndex,
        placeId = id,
        placeName = name,
        lat = lat,
        lon = lon,
        radiusMetres = radiusMetres
    )
}

fun ExpirationDto.toDeadline(elapsedNow: Long): Long {
    return elapsedNow + secondsLeft * 1000L
}

fun ExpirationDto.toBoardEntity(elapsedNow: Long, bootCount: Int) : BoardEntity {
    return BoardEntity(
        boardDate = date,
        deadline = toDeadline(elapsedNow),
        bootCount = bootCount
    )
}

fun BoardPlaceEntity.toModel() : BoardPlace {
    return BoardPlace(
        id = placeId,
        name = placeName,
        lat = lat,
        lon = lon,
        radiusMetres = radiusMetres,
        visited = visited,
        positionIndex = positionIndex
    )
}

fun BoardWithPlaces.toModel() : Board {
    return Board(
        date = board.boardDate,
        places = places.sortedBy { it.positionIndex }.map { it.toModel() },
        hasBingo = board.hasBingo,
        discovered = board.discovered,
        bingoLine = board.bingoLine
    )
}