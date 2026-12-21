package pl.bingohood.app.repository

import pl.bingohood.app.dto.ExpirationDto
import pl.bingohood.app.dto.PlaceDto
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity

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

fun ExpirationDto.toEntity(elapsedNow: Long, bootCount: Int) : BoardEntity {
    return BoardEntity(
        boardDate = date,
        deadline = toDeadline(elapsedNow),
        bootCount = bootCount
    )
}

// todo
//BoardPlaceEntity.toModel
//BoardWithPlaces.toModel()