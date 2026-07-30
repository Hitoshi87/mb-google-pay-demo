import http from "node:http";
import crypto from "node:crypto";

const PORT = Number(process.env.PORT || 5050);
const MODE = process.env.PAYMENT_MODE || "mock";

function json(res, status, body) {
  const payload = JSON.stringify(body, null, 2);
  res.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "content-length": Buffer.byteLength(payload),
  });
  res.end(payload);
}

async function readJson(req) {
  const chunks = [];
  let total = 0;

  for await (const chunk of req) {
    total += chunk.length;
    if (total > 256 * 1024) {
      throw new Error("PAYLOAD_TOO_LARGE");
    }
    chunks.push(chunk);
  }

  const text = Buffer.concat(chunks).toString("utf8");
  return text ? JSON.parse(text) : {};
}

function validateAuthorizeRequest(body) {
  const errors = [];
  if (!body.orderId || typeof body.orderId !== "string") errors.push("orderId is required");
  if (!body.paymentToken || typeof body.paymentToken !== "string") errors.push("paymentToken is required");
  if (body.currency !== "VND") errors.push("currency must be VND");

  const amount = Number(body.amount);
  if (!Number.isFinite(amount) || amount <= 0 || !Number.isInteger(amount)) {
    errors.push("amount must be a positive integer for VND");
  }

  return errors;
}

function tokenFingerprint(token) {
  return crypto.createHash("sha256").update(token, "utf8").digest("hex").slice(0, 16);
}

async function authorizeWithMockGateway(request) {
  // ENVIRONMENT_TEST + gateway="example" trả token mẫu, không thể charge.
  // Không lưu token; chỉ dùng fingerprint để đối chiếu log test.
  return {
    approved: true,
    provider: "MOCK_MB_ADAPTER",
    providerReference: `MBMOCK-${Date.now()}`,
    authorizationCode: "TEST00",
    message: "Mock approved. No real money was charged.",
    tokenFingerprint: tokenFingerprint(request.paymentToken),
  };
}

async function authorizeWithMbGateway(_request) {
  /*
   * CHƯA THỂ TRIỂN KHAI từ tài liệu công khai.
   * Bạn cần MB/PSP cung cấp tối thiểu:
   * - sandbox endpoint nhận Google Pay gateway token;
   * - gateway name + gatewayMerchantId được Google Pay công nhận;
   * - merchant credentials, phương thức ký request và callback verification;
   * - mapping amount/order/idempotency/refund/settlement;
   * - quy trình chứng nhận production.
   *
   * Không gửi token Google Pay vào endpoint MB Payment Hub MiniApp một cách suy đoán.
   */
  throw new Error("MB_GATEWAY_NOT_CONFIGURED");
}

const server = http.createServer(async (req, res) => {
  try {
    if (req.method === "GET" && req.url === "/health") {
      return json(res, 200, { status: "ok", mode: MODE, time: new Date().toISOString() });
    }

    if (req.method === "POST" && req.url === "/api/payments/google-pay/authorize") {
      const body = await readJson(req);
      const errors = validateAuthorizeRequest(body);
      if (errors.length) {
        return json(res, 400, { approved: false, errors });
      }

      const result = MODE === "mb"
        ? await authorizeWithMbGateway(body)
        : await authorizeWithMockGateway(body);

      // Chỉ log metadata an toàn; tuyệt đối không log paymentToken.
      console.log(JSON.stringify({
        event: "google_pay_authorization",
        orderId: body.orderId,
        amount: body.amount,
        currency: body.currency,
        cardNetwork: body.cardNetwork || null,
        cardLast4: body.cardLast4 || null,
        approved: result.approved,
        tokenFingerprint: result.tokenFingerprint,
      }));

      return json(res, result.approved ? 200 : 402, {
        orderId: body.orderId,
        amount: body.amount,
        currency: body.currency,
        ...result,
      });
    }

    return json(res, 404, { error: "NOT_FOUND" });
  } catch (error) {
    const code = error?.message === "PAYLOAD_TOO_LARGE" ? 413 : 500;
    return json(res, code, {
      approved: false,
      error: error?.message || "INTERNAL_ERROR",
    });
  }
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`Demo backend listening on http://0.0.0.0:${PORT}`);
  console.log(`PAYMENT_MODE=${MODE}`);
});
