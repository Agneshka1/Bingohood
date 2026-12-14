package pl.bingohood.app.repository

sealed class BoardRepositoryException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    class Network(cause: Throwable) :
        BoardRepositoryException("Brak połączenia z internetem", cause)

    class Server(cause: Throwable) :
        BoardRepositoryException("Błąd serwera", cause)

    class InvalidData(cause: Throwable) :
        BoardRepositoryException("Nieprawidłowy format danych", cause)
}