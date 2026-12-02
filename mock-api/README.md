# HealthDekho demo facade

This FastAPI service mimics the routes used by `frontHealth` and returns only the sample customers, products, policies, and recommendations in the provided `../data.sql` seed set. It has no database and does not save signups, recommendations, or registrations.

Seeded accounts use `password123`. Login returns an unsigned demo token for frontend routing; it is not authentication or authorization and must not be used for real customer data.

## Run locally

```sh
python -m venv .venv
pip install -r requirements.txt
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

The frontend defaults to `http://localhost:8000`. Set `VITE_API_URL` to the deployed API origin when building the frontend. For Render, set the service root directory to `mock-api`, build command to `pip install -r requirements.txt`, and start command to `uvicorn main:app --host 0.0.0.0 --port $PORT`.

Available demo emails: `rahul@gmail.com`, `priya@gmail.com`, `amit@gmail.com`, `neha@gmail.com`, `vikas@gmail.com`.
