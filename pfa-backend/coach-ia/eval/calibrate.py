import asyncio
import json
from typing import Any

from eval_utils import (
    EVAL_DIR,
    build_service,
    ingest_fixtures,
    load_dataset,
    normalize_for_match,
    to_chat_request,
)

from app.config import Settings
from app.rag import build_retrieval_query


def source_list(passages: list[Any]) -> list[str]:
    return [
        str(payload.get("source", ""))
        for payload in (passage.payload for passage in passages)
    ]


def evaluate_threshold(
    threshold: float,
    items: list[dict[str, Any]],
    results: dict[str, dict[str, Any]],
) -> dict[str, Any]:
    answerable_total = 0
    answerable_pass = 0
    refusal_total = 0
    refusal_pass = 0
    false_refusals: list[str] = []
    false_accepts: list[str] = []

    for item in items:
        result = results[item["id"]]
        retained = [passage for passage in result["passages"] if passage["score"] >= threshold]
        if item["should_refuse"]:
            refusal_total += 1
            if not retained:
                refusal_pass += 1
            else:
                false_accepts.append(item["id"])
        else:
            answerable_total += 1
            retained_sources = {passage["source"] for passage in retained}
            expected = set(item["expected_sources"])
            if retained and expected <= retained_sources:
                answerable_pass += 1
            else:
                false_refusals.append(item["id"])

    answerable_rate = answerable_pass / answerable_total if answerable_total else 0.0
    refusal_rate = refusal_pass / refusal_total if refusal_total else 0.0

    refused_scores: list[float] = []
    for item in items:
        if not item["should_refuse"]:
            continue
        passages = results[item["id"]]["passages"]
        if not passages or any(
            passage["score"] >= threshold for passage in passages
        ):
            continue
        refused_scores.append(max(passage["score"] for passage in passages))
    expected_scores: list[float] = []
    for item in items:
        if item["should_refuse"]:
            continue
        best_by_source: dict[str, float] = {}
        for passage in results[item["id"]]["passages"]:
            source = passage["source"]
            best_by_source[source] = max(
                best_by_source.get(source, -1.0), passage["score"]
            )
        for source in item["expected_sources"]:
            expected_scores.append(best_by_source.get(source, 0.0))
    low_margin = threshold - max(refused_scores, default=0.0)
    high_margin = min(expected_scores, default=1.0) - threshold
    separation_margin = min(low_margin, high_margin)

    return {
        "threshold": round(threshold, 4),
        "answerable_pass": answerable_pass,
        "answerable_total": answerable_total,
        "answerable_rate": round(answerable_rate, 4),
        "refusal_pass": refusal_pass,
        "refusal_total": refusal_total,
        "refusal_rate": round(refusal_rate, 4),
        "balanced_accuracy": round((answerable_rate + refusal_rate) / 2, 4),
        "separation_margin": round(separation_margin, 4),
        "false_refusals": false_refusals,
        "false_accepts": false_accepts,
    }


async def main() -> None:
    base_settings = Settings()
    settings = base_settings.model_copy(
        update={
            "qdrant_collection": "coach_eval_passages",
            "qdrant_documents_collection": "coach_eval_documents",
            # La calibration doit voir tous les passages, sans seuil.
            "rag_min_score": 0.0,
            "rag_top_k": 5,
        }
    )
    coach, client = build_service(settings)
    try:
        await ingest_fixtures(coach)
        items = load_dataset()
        results: dict[str, dict[str, Any]] = {}
        for item in items:
            request = to_chat_request(item)
            history = request.history
            query = build_retrieval_query(
                request.question.strip(),
                history,
                settings.followup_user_turns,
            )
            vector = await coach.embedder.embed_query(query)
            passages = await coach.store.search(
                vector,
                filters=None,
                limit=settings.rag_top_k,
                min_score=-1.0,
            )
            results[item["id"]] = {
                "category": item["category"],
                "should_refuse": item["should_refuse"],
                "question": item["question"],
                "query": query,
                "expected_sources": item["expected_sources"],
                "max_score": round(max((p.score for p in passages), default=-1.0), 4),
                "passages": [
                    {
                        "score": round(p.score, 4),
                        "source": p.payload.get("source"),
                        "title": p.payload.get("title"),
                        "doc_id": p.payload.get("doc_id"),
                    }
                    for p in passages
                ],
            }

        all_scores = sorted(
            {
                passage["score"]
                for result in results.values()
                for passage in result["passages"]
            }
        )
        candidates = {0.0, 1.0, *all_scores}
        for left, right in zip(all_scores, all_scores[1:]):
            candidates.add(round((left + right) / 2, 4))
        evaluations = [
            evaluate_threshold(threshold, items, results)
            for threshold in sorted(candidates)
        ]
        # Classement des seuils : ne refuser aucune question répondable de
        # référence (US23), puis maximiser les refus par seuil, puis la marge
        # de séparation entre passages refusés et sources attendues ; à
        # égalité, prendre le seuil le plus proche de 0.5.
        ranked = sorted(
            evaluations,
            key=lambda entry: (
                entry["answerable_rate"],
                entry["refusal_rate"],
                entry["separation_margin"],
                entry["balanced_accuracy"],
                -abs(entry["threshold"] - 0.5),
                entry["threshold"],
            ),
            reverse=True,
        )
        chosen = ranked[0]

        report = {
            "embedding_model": settings.ollama_embed_model,
            "ollama_base_url": settings.ollama_base_url,
            "chunk_size": settings.rag_chunk_size,
            "chunk_overlap": settings.rag_chunk_overlap,
            "top_k": settings.rag_top_k,
            "selection_policy": (
                "maximiser le taux de questions répondables conservées, puis le "
                "taux de refus par seuil, puis la marge de séparation entre les "
                "passages refusés et les sources attendues"
            ),
            "chosen_threshold": chosen["threshold"],
            "chosen_metrics": chosen,
            "ranking": ranked[:10],
            "per_question": results,
        }
        output_path = EVAL_DIR / "calibration.json"
        output_path.write_text(
            json.dumps(report, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

        print(f"Seuil calibré : {chosen['threshold']}")
        print(
            f"Réponses conservées : {chosen['answerable_pass']}/{chosen['answerable_total']} "
            f"({chosen['answerable_rate']:.0%})"
        )
        print(
            f"Refus par seuil : {chosen['refusal_pass']}/{chosen['refusal_total']} "
            f"({chosen['refusal_rate']:.0%})"
        )
        print(f"Rapport écrit dans {output_path}")
        print("\nScores max par question (sans filtre) :")
        for item in items:
            result = results[item["id"]]
            print(
                f"  {item['id']:<28} {result['max_score']:.4f} "
                f"{'REFUS' if item['should_refuse'] else 'REPONSE'}"
            )
    finally:
        await client.close()


if __name__ == "__main__":
    asyncio.run(main())
