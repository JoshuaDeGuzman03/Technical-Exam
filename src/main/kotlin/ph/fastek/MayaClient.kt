package ph.fastek

import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import ph.fastek.dto.MayaResult
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.Base64

@ApplicationScoped
class MayaClient {

    private val client: HttpClient = HttpClient.newHttpClient()

    @ConfigProperty(name = "maya.base-url")
    lateinit var baseUrl: String

    @ConfigProperty(name = "maya.checkout-key")
    lateinit var checkoutKey: String

    @ConfigProperty(name = "maya.payment-key")
    lateinit var paymentKey: String

    private fun basicAuth(rawKey: String): String {
        val token = Base64.getEncoder()
            .encodeToString("${rawKey.trim()}:".toByteArray(StandardCharsets.UTF_8))
        return "Basic $token"
    }

    fun createCheckout(payloadJson: String): MayaResult {
        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl/checkout/v1/checkouts"))
            .timeout(Duration.ofSeconds(20))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("Authorization", basicAuth(checkoutKey)) // pk
            .POST(HttpRequest.BodyPublishers.ofString(payloadJson))
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return MayaResult(response.statusCode(), response.body())
    }

    fun getPaymentStatus(paymentId: String): MayaResult {
        val safeId = URLEncoder.encode(paymentId.trim(), StandardCharsets.UTF_8)

        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl/payments/v1/payments/$safeId"))
            .timeout(Duration.ofSeconds(20))
            .header("Accept", "application/json")
            .header("Authorization", basicAuth(paymentKey)) // sk
            .GET()
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return MayaResult(response.statusCode(), response.body())
    }
}
