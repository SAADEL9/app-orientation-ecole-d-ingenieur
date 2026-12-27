import pytest
from cryptography.hazmat.primitives.asymmetric import rsa

from conftest import chat, import_document, reindex_document


def auth(token: str) -> dict[str, str]:
    return {"Authorization": f"Bearer {token}"}


@pytest.mark.asyncio
async def test_chat_requires_authenticated_user(ctx):
    missing = await ctx.client.post("/chat", json={"question": "Bonjour"})
    assert missing.status_code == 401
    assert missing.headers.get("www-authenticate") == "Bearer"

    malformed = await ctx.client.post(
        "/chat",
        headers=auth("not.a.jwt"),
        json={"question": "Bonjour"},
    )
    assert malformed.status_code == 401

    basic = await ctx.client.post(
        "/chat",
        headers={"Authorization": "Basic dXNlcjpwYXNz"},
        json={"question": "Bonjour"},
    )
    assert basic.status_code == 401

    student = await chat(ctx, "Bonjour")
    assert student.status_code == 200


@pytest.mark.asyncio
async def test_rs256_signature_expiry_issuer_and_algorithm_checks(ctx, rsa_keys):
    _, public_key = rsa_keys
    other_key = rsa.generate_private_key(public_exponent=65537, key_size=2048)

    cases = {
        "bad_signature": ctx.make_token(private_key_override=other_key),
        "expired": ctx.make_token(expires_in=-10),
        "wrong_issuer": ctx.make_token(issuer="autre-emetteur"),
        "hs256": ctx.make_token(
            algorithm="HS256", private_key_override="a" * 40
        ),
    }
    for name, token in cases.items():
        response = await chat(ctx, "Bonjour", token=token)
        assert response.status_code == 401, name

    # Le jeton correct passe bien la vérification réelle RS256.
    valid = ctx.make_token()
    ok = await chat(ctx, "Bonjour", token=valid)
    assert ok.status_code == 200


@pytest.mark.asyncio
async def test_admin_endpoints_require_admin_role(ctx):
    admin_import = await import_document(ctx, token=ctx.admin_token, content="Fictif admin.")
    assert admin_import.status_code == 201
    doc_id = admin_import.json()["doc_id"]

    student_import = await import_document(
        ctx, token=ctx.student_token, content="Fictif étudiant."
    )
    assert student_import.status_code == 403

    anonymous_import = await import_document(ctx, token="", content="Fictif anonyme.")
    assert anonymous_import.status_code == 401

    student_reindex = await reindex_document(
        ctx, doc_id, token=ctx.student_token, content="Fictif modifié."
    )
    assert student_reindex.status_code == 403

    anonymous_reindex = await reindex_document(
        ctx, doc_id, token="", content="Fictif modifié."
    )
    assert anonymous_reindex.status_code == 401

    admin_reindex = await reindex_document(
        ctx,
        doc_id,
        token=ctx.admin_token,
        content="Fictif admin mis à jour.",
    )
    assert admin_reindex.status_code == 200
    assert admin_reindex.json()["replaced"] is True


@pytest.mark.asyncio
async def test_invalid_tokens_rejected_on_admin_endpoints(ctx, rsa_keys):
    other_key = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    bad_admin = ctx.make_token(roles=("ADMIN",), private_key_override=other_key)
    response = await import_document(ctx, token=bad_admin, content="Fictif.")
    assert response.status_code == 401

    expired_admin = ctx.make_token(roles=("ADMIN",), expires_in=-10)
    response = await import_document(ctx, token=expired_admin, content="Fictif.")
    assert response.status_code == 401
