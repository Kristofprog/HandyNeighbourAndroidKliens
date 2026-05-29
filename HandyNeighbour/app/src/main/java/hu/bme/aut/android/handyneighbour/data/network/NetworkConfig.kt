package hu.bme.aut.android.handyneighbour.data.network

object NetworkConfig {
    private const val IP_ADDRESS = "192.168.0.192"
    const val BASE_URL = "http://$IP_ADDRESS:8080"
    const val WS_URL = "http://$IP_ADDRESS:8080/api/ws-connect/websocket"
}
