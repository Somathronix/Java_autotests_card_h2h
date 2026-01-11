package example; // declaring the path src/test/java/example/

import io.restassured.http.ContentType; 
import org.junit.jupiter.api.Test;

import java.util.UUID; // for generating unique identifiers (request_id, order_id)

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class CardProcessingH2H_3ds_IntegrationTest {

  private static final String PSP_BASE_URL =
      System.getProperty("psp.baseUrl", "https://h2h-gateway.randompsp.tld");

  private static final String PSP_API_KEY =
      System.getProperty("psp.apiKey", "rand_test_key_123");

  @Test
  void cardPayinInit_shouldReturn200_and3dsRedirectUrl() {
    String merchantId = System.getProperty("psp.merchantId", "mrc_xxx");
    String callbackUrl = System.getProperty("psp.callbackUrl", "https://merchant.example.net/callbacks/psp/payin");
    String returnUrl = System.getProperty("psp.returnUrl", "https://merchant.example.net/payments/return");

    String requestId = "req-" + UUID.randomUUID();
    String orderId = "order-" + UUID.randomUUID();

    String body = """
      {
        "request_id": "%s",
        "merchant_id": "%s",
        "operation": "payin_init",
        "order": {
          "id": "%s",
          "amount": 1999,
          "currency": "EUR",
          "description": "Test card payment (3DS expected)"
        },
        "customer": {
          "id": "cust_xxx",
          "email": "user***@example.net",
          "phone": "+31*******78",
          "first_name": "TEST",
          "last_name": "USER",
          "country": "XX",
          "locale": "en-XX",
          "ip": "203.0.113.xxx",
          "user_agent": "Mozilla/5.0"
        },
        "billing_address": {
          "line1": "Street ***",
          "city": "City",
          "postal_code": "*****",
          "country": "XX"
        },
        "payment_method": {
          "type": "card",
          "card": {
            "pan": "400000******1091",
            "exp_month": "12",
            "exp_year": "2030",
            "cvv": "***",
            "holder": "TEST USER"
          }
        },
        "three_ds": {
          "challenge_preference": "challenge_if_available",
          "return_url": "%s"
        },
        "notification": {
          "callback_url": "%s"
        }
      }
    """.formatted(
      requestId,
      merchantId,
      orderId,
      returnUrl,
      callbackUrl
    );

    String response =
      given()
        .baseUri(PSP_BASE_URL)
        .contentType(ContentType.JSON)
        .header("Authorization", "Bearer " + PSP_API_KEY)
        .header("X-Request-Id", requestId)
        .body(body)
      .when()
        .post("/v1/h2h/card/payins/init")
      .then()
        .statusCode(200)
        .extract().asString();

    assertThat(response).containsIgnoringCase("3ds");
    assertThat(response).containsIgnoringCase("redirect");
    assertThat(response).contains("http");
    assertThat(response).containsIgnoringCase("status");
  }
}
