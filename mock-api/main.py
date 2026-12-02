import base64
import hmac
import os
from typing import Optional

from fastapi import FastAPI, Header, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from starlette.requests import Request
from starlette.responses import JSONResponse

app = FastAPI(title="HealthDekho Demo Facade")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.exception_handler(HTTPException)
async def http_error(request: Request, error: HTTPException):
    detail = error.detail
    body = detail if isinstance(detail, dict) and "message" in detail else {"message": str(detail)}
    return JSONResponse(status_code=error.status_code, content=body, headers=error.headers)

PASSWORD = os.getenv("MOCK_PASSWORD", "password123")

CUSTOMERS = [
    {"customerId": 1, "customerName": "Rahul Sharma", "email": "rahul@gmail.com", "dateOfBirth": "1990-05-15", "phoneNumber": "9876543210", "address": "Delhi"},
    {"customerId": 2, "customerName": "Priya Verma", "email": "priya@gmail.com", "dateOfBirth": "1985-08-20", "phoneNumber": "9876543211", "address": "Noida"},
    {"customerId": 3, "customerName": "Amit Kumar", "email": "amit@gmail.com", "dateOfBirth": "1995-02-10", "phoneNumber": "9876543212", "address": "Gurgaon"},
    {"customerId": 4, "customerName": "Neha Singh", "email": "neha@gmail.com", "dateOfBirth": "1992-11-25", "phoneNumber": "9876543213", "address": "Lucknow"},
    {"customerId": 5, "customerName": "Vikas Mehta", "email": "vikas@gmail.com", "dateOfBirth": "1988-03-12", "phoneNumber": "9876543214", "address": "Jaipur"},
]

PRODUCTS = [
    {"productId": 1, "productCode": "LIFE001", "policyName": "Secure Life Plan", "policyType": "LIFE", "policyTermYears": 10, "premiumFrequency": "MONTHLY", "premiumAmount": 850, "sumInsured": 1000000},
    {"productId": 2, "productCode": "HEALTH001", "policyName": "Health Plus Plan", "policyType": "HEALTH", "policyTermYears": 5, "premiumFrequency": "MONTHLY", "premiumAmount": 1200, "sumInsured": 500000},
    {"productId": 3, "productCode": "MOTOR001", "policyName": "Motor Shield Plan", "policyType": "MOTOR", "policyTermYears": 1, "premiumFrequency": "MONTHLY", "premiumAmount": 1500, "sumInsured": 500000},
    {"productId": 4, "productCode": "HEALTH002", "policyName": "Family Health Plan", "policyType": "HEALTH", "policyTermYears": 5, "premiumFrequency": "MONTHLY", "premiumAmount": 2000, "sumInsured": 1000000},
]

POLICIES = [
    {"policyId": 1, "customerId": 1, "policyNumber": "HDK-2026-1001", "policyName": "Health Plus Plan", "policyType": "HEALTH", "policyTermYears": 5, "policyStartDate": "2026-01-01", "policyMaturityDate": "2031-01-01", "premiumFrequency": "MONTHLY", "premiumAmount": 1200, "sumInsured": 500000, "totalPremiumPayable": 72000, "policyStatus": "ACTIVE"},
    {"policyId": 2, "customerId": 2, "policyNumber": "HDK-2026-1002", "policyName": "Secure Life Plan", "policyType": "LIFE", "policyTermYears": 10, "policyStartDate": "2026-03-01", "policyMaturityDate": "2036-03-01", "premiumFrequency": "MONTHLY", "premiumAmount": 850, "sumInsured": 1000000, "totalPremiumPayable": 102000, "policyStatus": "ACTIVE"},
    {"policyId": 3, "customerId": 3, "policyNumber": "HDK-2026-1003", "policyName": "Motor Shield Plan", "policyType": "MOTOR", "policyTermYears": 1, "policyStartDate": "2026-06-01", "policyMaturityDate": "2027-06-01", "premiumFrequency": "MONTHLY", "premiumAmount": 1500, "sumInsured": 500000, "totalPremiumPayable": 18000, "policyStatus": "ACTIVE"},
]

RECOMMENDATIONS = [
    {"recommendationId": 1, "customerId": 1, "productId": 4, "productCode": "HEALTH002", "recommendationReason": "Family health coverage is suitable based on the stated goal.", "suitabilityDescription": "Recommended based on the customer goal and available product information."},
    {"recommendationId": 2, "customerId": 2, "productId": 1, "productCode": "LIFE001", "recommendationReason": "Life insurance provides financial protection over the selected policy term.", "suitabilityDescription": "Recommended based on the customer goal and available product information."},
    {"recommendationId": 3, "customerId": 4, "productId": 1, "productCode": "LIFE001", "recommendationReason": "Life insurance may support the stated financial protection goal.", "suitabilityDescription": "Recommended based on the customer goal and available product information."},
]

class LoginRequest(BaseModel):
    email: str
    password: str


class SignupRequest(BaseModel):
    email: str
    password: str
    customerName: str
    dateOfBirth: str
    phoneNumber: str


class RecommendationRequest(BaseModel):
    dateOfBirth: Optional[str] = None
    insuranceGoals: Optional[str] = None
    preferredTermYears: Optional[int] = None
    preferredPolicyType: Optional[str] = None


class RegistrationRequest(BaseModel):
    productId: int
    policyStartDate: Optional[str] = None
    recommendationItemId: Optional[int] = None


def make_token(email: str) -> str:
    encoded = base64.urlsafe_b64encode(email.encode()).decode().rstrip("=")
    return f"demo.{encoded}"


def current_customer(authorization: Optional[str]) -> dict:
    if not authorization or not authorization.startswith("Bearer demo."):
        raise HTTPException(status_code=401, detail={"message": "Demo sign-in required"})
    encoded = authorization.removeprefix("Bearer demo.")
    try:
        email = base64.urlsafe_b64decode(encoded + "=" * (-len(encoded) % 4)).decode()
    except Exception:
        raise HTTPException(status_code=401, detail={"message": "Invalid demo token"})
    customer = next((row for row in CUSTOMERS if row["email"] == email), None)
    if not customer:
        raise HTTPException(status_code=401, detail={"message": "Invalid demo token"})
    return customer


def recommendation_response(row: dict) -> dict:
    product = next(product for product in PRODUCTS if product["productId"] == row["productId"])
    return {
        "recommendationId": row["recommendationId"],
        "productId": product["productId"],
        "productCode": product["productCode"],
        "policyName": product["policyName"],
        "policyType": product["policyType"],
        "policyTermYears": product["policyTermYears"],
        "sumInsured": product["sumInsured"],
        "premiumFrequency": product["premiumFrequency"],
        "premiumAmount": product["premiumAmount"],
        "recommendationReason": row["recommendationReason"],
        "suitabilityDescription": row["suitabilityDescription"],
    }


@app.get("/health")
def health():
    return {"status": "ok", "mode": "demo"}


@app.post("/api/auth/login")
def login(request: LoginRequest):
    customer = next((row for row in CUSTOMERS if row["email"] == request.email), None)
    if not customer or not hmac.compare_digest(request.password, PASSWORD):
        raise HTTPException(status_code=401, detail={"message": "Invalid email or password"})
    return {"token": make_token(customer["email"]), "customerId": customer["customerId"], "customerName": customer["customerName"], "email": customer["email"]}


@app.post("/api/customers", status_code=409)
def signup(request: SignupRequest):
    existing = next((row for row in CUSTOMERS if row["email"] == request.email), None)
    message = "Customer already exists in demo data" if existing else "Demo mode does not create or store new customers"
    raise HTTPException(status_code=409, detail={"message": message})


@app.get("/api/customers/me")
def profile(authorization: Optional[str] = Header(default=None)):
    customer = current_customer(authorization)
    return {key: customer[key] for key in ("customerId", "customerName", "email", "dateOfBirth", "phoneNumber")}


@app.get("/api/products")
def products():
    return PRODUCTS


@app.get("/api/dashboard/policies")
def policies(authorization: Optional[str] = Header(default=None)):
    customer = current_customer(authorization)
    return [{key: value for key, value in row.items() if key != "customerId"} for row in POLICIES if row["customerId"] == customer["customerId"]]


@app.get("/api/dashboard/available-products")
def available_products(authorization: Optional[str] = Header(default=None)):
    customer = current_customer(authorization)
    owned = {row["policyName"] for row in POLICIES if row["customerId"] == customer["customerId"]}
    return [product for product in PRODUCTS if product["policyName"] not in owned]


@app.post("/api/recommendations")
def recommendations(request: Optional[RecommendationRequest] = None, authorization: Optional[str] = Header(default=None)):
    customer = current_customer(authorization)
    rows = [row for row in RECOMMENDATIONS if row["customerId"] == customer["customerId"]]
    return [recommendation_response(row) for row in rows]


@app.get("/api/recommendations/history")
def recommendation_history(authorization: Optional[str] = Header(default=None)):
    customer = current_customer(authorization)
    rows = [row for row in RECOMMENDATIONS if row["customerId"] == customer["customerId"]]
    return [recommendation_response(row) for row in reversed(rows)]


@app.post("/api/policies/register")
def register_policy(request: RegistrationRequest, authorization: Optional[str] = Header(default=None)):
    customer = current_customer(authorization)
    product = next((row for row in PRODUCTS if row["productId"] == request.productId), None)
    if not product:
        raise HTTPException(status_code=404, detail={"message": "Product not found"})
    owned = any(row["customerId"] == customer["customerId"] and row["policyName"] == product["policyName"] for row in POLICIES)
    if owned:
        raise HTTPException(status_code=400, detail={"message": "Customer is already registered for this product"})
    return {"message": "Demo mode only: policy registration was not saved."}
