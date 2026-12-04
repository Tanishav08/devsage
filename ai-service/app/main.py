
from fastapi import FastAPI

app = FastAPI(
    title="DevSage AI Service",
    description="AI-powered engineering knowledge assistant",
    version="1.0.0",
    telemetry={
        "tracing": False,
        "metrics": False,
        "logs": False
    }
)


@app.get("/api/health")
def health_check():
    return {
        "status": "UP",
        "service": "devsage-ai-service"
    }


@app.get("/")
def root():
    return {
        "message": "Welcome to DevSage AI Service"
    }
