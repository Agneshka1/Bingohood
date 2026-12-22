package pl.bingohood.app.network

sealed class BoardNetworkException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    class Network(cause: Throwable) :
        BoardNetworkException("Brak połączenia z internetem", cause)

    class Server(cause: Throwable) :
        BoardNetworkException("Błąd serwera", cause)

    class InvalidData(cause: Throwable) :
        BoardNetworkException("Nieprawidłowy format danych", cause)
}