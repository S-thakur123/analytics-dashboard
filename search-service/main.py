from fastapi import FastAPI, Query
from elasticsearch import Elasticsearch

app = FastAPI(title="Search & Discovery Service")

# Connect to Elasticsearch
es = Elasticsearch(["http://localhost:9200"])

@app.get("/search")
async def search_events(user_id: str = Query(None), min_value: float = Query(None)):
    # Build a complex Elasticsearch query
    query = {"bool": {"must": []}}

    if user_id:
        query["bool"]["must"].append({"match": {"userId": user_id}})
    if min_value:
        query["bool"]["must"].append({"range": {"value": {"gte": min_value}}})

    # Execute the search
    response = es.search(index="transactions", query=query)

    # Format and return results
    results = [hit["_source"] for hit in response["hits"]["hits"]]
    return {"total": len(results), "data": results}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8001) # Port 8001 to avoid conflict with ML