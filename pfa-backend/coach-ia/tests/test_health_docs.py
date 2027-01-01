import pytest


@pytest.mark.asyncio
async def test_health_and_openapi_docs_available(ctx):
    health = await ctx.client.get("/health")
    assert health.status_code == 200
    assert health.json() == {"status": "ok", "service": "coach-ia"}

    openapi = await ctx.client.get("/openapi.json")
    assert openapi.status_code == 200
    paths = openapi.json()["paths"]
    assert "/chat" in paths
    assert "/admin/documents/import" in paths
    assert "/admin/documents/reindex" in paths

    docs = await ctx.client.get("/docs")
    assert docs.status_code == 200
    assert "swagger" in docs.text.lower()
