from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import numpy as np

app = FastAPI(title="Analytics ML Service")

class DataInput(BaseModel):
    values: list[float]

@app.get("/")
def read_root():
    return {"status": "ML Service Online"}

@app.post("/predict")
async def predict_trend(data: DataInput):
    if len(data.values) < 2:
        return {"prediction": 0.0, "trend": "stable", "info": "Need more data"}

    # Basic Linear Trend Calculation (The "Algorithm")
    y = np.array(data.values)
    x = np.arange(len(y))

    # Simple slope calculation: (y2 - y1) / (x2 - x1)
    slope = (y[-1] - y[0]) / (len(y) - 1)

    prediction = y[-1] + slope
    trend = "upward" if slope > 0 else "downward"

    return {
        "predicted_next_value": round(float(prediction), 2),
        "trend": trend,
        "slope": round(float(slope), 4)
    }

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)