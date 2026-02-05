package ph.fastek

import com.fasterxml.jackson.databind.ObjectMapper
import io.smallrye.common.annotation.Blocking
import jakarta.inject.Inject
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import ph.fastek.dto.ErrorResponse
import ph.fastek.dto.MayaResult
import java.util.UUID

@Path("/api/payments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
class PaymentResource {

    @Inject lateinit var mayaClient: MayaClient
    @Inject lateinit var objectMapper: ObjectMapper

    @POST
    @Path("checkout")
    fun checkout(body: String): Response {
        return try {
            objectMapper.readTree(body)

            val result: MayaResult = mayaClient.createCheckout(body)

            Response.status(result.status)
                .entity(objectMapper.readTree(result.body))
                .build()

        } catch (ex: Exception) {
            Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse(ex.message ?: "Checkout failed"))
                .build()
        }
    }

    @GET
    @Path("status/{paymentId}")
    fun paymentStatus(@PathParam("paymentId") paymentId: String): Response {

        if (!isUuid(paymentId)) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse("Invalid paymentId. Expected UUID format."))
                .build()
        }

        return try {
            val result: MayaResult = mayaClient.getPaymentStatus(paymentId)

            Response.status(result.status)
                .entity(objectMapper.readTree(result.body))
                .build()

        } catch (ex: Exception) {
            Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(ErrorResponse(ex.message ?: "Unable to get payment status"))
                .build()
        }
    }

    @GET
    @Path("callback/success")
    fun successCallback(
        @QueryParam("paymentId") paymentId: String?,
        @QueryParam("checkoutId") checkoutId: String?
    ): Response {
        return Response.ok(
            mapOf(
                "status" to "success",
                "paymentId" to paymentId,
                "checkoutId" to checkoutId
            )
        ).build()
    }

    @GET
    @Path("callback/failure")
    fun failureCallback(
        @QueryParam("paymentId") paymentId: String?,
        @QueryParam("checkoutId") checkoutId: String?
    ): Response {
        return Response.ok(
            mapOf(
                "status" to "failure",
                "paymentId" to paymentId,
                "checkoutId" to checkoutId
            )
        ).build()
    }

    @GET
    @Path("callback/cancel")
    fun cancelCallback(
        @QueryParam("paymentId") paymentId: String?,
        @QueryParam("checkoutId") checkoutId: String?
    ): Response {
        return Response.ok(
            mapOf(
                "status" to "cancel",
                "paymentId" to paymentId,
                "checkoutId" to checkoutId
            )
        ).build()
    }

    private fun isUuid(value: String): Boolean =
        try { UUID.fromString(value); true } catch (_: Exception) { false }
}
