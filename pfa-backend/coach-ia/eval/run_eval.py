import argparse
import asyncio
import json
from pathlib import Path
from typing import Any

from eval_utils import (
    EVAL_DIR,
    build_service,
    ingest_fixtures,
    is_refusal,
    keywords_match,
    load_dataset,
    to_chat_request,
)

from app.config import Settings


async def main() -> None:
    parser = argparse.ArgumentParser(
        description="Évalue le coach IA sur le jeu de questions français."
    )
    parser.add_argument(
        "--min-score",
        type=float,
        default=None,
        help="Surcharge de RAG_MIN_SCORE pour cette exécution.",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=EVAL_DIR / "evaluation_report.json",
        help="Chemin du rapport JSON à écrire.",
    )
    args = parser.parse_args()

    base_settings = Settings()
    overrides: dict[str, Any] = {
        "qdrant_collection": "coach_eval_passages",
        "qdrant_documents_collection": "coach_eval_documents",
    }
    if args.min_score is not None:
        overrides["rag_min_score"] = args.min_score
    settings = base_settings.model_copy(update=overrides)

    coach, client = build_service(settings)
    try:
        await ingest_fixtures(coach)
        items = load_dataset()
        results: list[dict[str, Any]] = []

        for item in items:
            request = to_chat_request(item)
            plan = await coach.prepare_chat(request)
            events = [
                (event, data) async for event, data in coach.stream_answer(plan)
            ]
            answer = "".join(
                data.get("text", "") for event, data in events if event == "token"
            )
            sources = next(
                (data.get("sources", []) for event, data in events if event == "sources"),
                [],
            )
            errors = [
                data.get("message") for event, data in events if event == "error"
            ]
            refusal_detected = is_refusal(answer)
            expected_sources = set(item.get("expected_sources", []))
            actual_sources = {source.get("source") for source in sources}
            keyword_ok = (
                keywords_match(answer, item.get("expected_keywords", []))
                if not item["should_refuse"]
                else None
            )
            if item["should_refuse"]:
                correct_refusal = refusal_detected and len(sources) == 0
                item_pass = correct_refusal
            else:
                grounded = expected_sources <= actual_sources
                item_pass = (
                    keyword_ok is True
                    and grounded
                    and not refusal_detected
                )
            results.append(
                {
                    "id": item["id"],
                    "category": item["category"],
                    "question": item["question"],
                    "should_refuse": item["should_refuse"],
                    "refused_by_threshold": plan.refusal,
                    "refusal_detected": refusal_detected,
                    "sources_count": len(sources),
                    "expected_sources_present": expected_sources <= actual_sources,
                    "keywords_ok": keyword_ok,
                    "errors": errors,
                    "pass": item_pass,
                    "answer": answer,
                    "sources": [
                        {
                            "title": source.get("title"),
                            "source": source.get("source"),
                            "version": source.get("version"),
                            "score": source.get("score"),
                        }
                        for source in sources
                    ],
                }
            )
            print(
                f"[{len(results)}/{len(items)}] {item['id']} : "
                f"{'OK' if item_pass else 'KO'}",
                flush=True,
            )

        answerable = [r for r in results if not r["should_refuse"]]
        refusal_items = [r for r in results if r["should_refuse"]]
        accurate = sum(
            1
            for r in answerable
            if r["keywords_ok"] and not r["refusal_detected"] and not r["errors"]
        )
        grounded = sum(
            1
            for r in answerable
            if r["expected_sources_present"] and not r["refusal_detected"] and not r["errors"]
        )
        correct_refusals = sum(
            1
            for r in refusal_items
            if r["refusal_detected"] and r["sources_count"] == 0 and not r["errors"]
        )
        false_refusals = sum(1 for r in answerable if r["refusal_detected"])
        overall_pass = sum(1 for r in results if r["pass"])

        summary = {
            "model": settings.ollama_llm_model,
            "embedding_model": settings.ollama_embed_model,
            "min_score": settings.rag_min_score,
            "total_questions": len(results),
            "answerable_total": len(answerable),
            "accuracy": round(accurate / len(answerable), 4) if answerable else 0.0,
            "source_grounding": round(grounded / len(answerable), 4) if answerable else 0.0,
            "refusal_total": len(refusal_items),
            "refusal_rate": (
                round(correct_refusals / len(refusal_items), 4) if refusal_items else 0.0
            ),
            "false_refusals": false_refusals,
            "questions_passed": overall_pass,
        }
        report = {"summary": summary, "results": results}
        args.output.write_text(
            json.dumps(report, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

        print("=== Évaluation du coach IA ===")
        print(f"Modèle LLM : {settings.ollama_llm_model}")
        print(f"Embeddings : {settings.ollama_embed_model}")
        print(f"Seuil RAG  : {settings.rag_min_score}")
        print(
            f"Exactitude (réponses répondables) : {accurate}/{len(answerable)} "
            f"({summary['accuracy']:.0%})"
        )
        print(
            f"Ancrage sur les sources : {grounded}/{len(answerable)} "
            f"({summary['source_grounding']:.0%})"
        )
        print(
            f"Refus corrects : {correct_refusals}/{len(refusal_items)} "
            f"({summary['refusal_rate']:.0%})"
        )
        print(f"Faux refus : {false_refusals}")
        print(f"Questions réussies : {overall_pass}/{len(results)}")
        print(f"Rapport écrit dans {args.output}")
        print("\nDétail :")
        for result in results:
            status = "OK " if result["pass"] else "KO "
            print(
                f"  {status} {result['id']:<28} "
                f"refus={result['refusal_detected']} "
                f"sources={result['sources_count']}"
            )
            if not result["pass"]:
                print(f"       réponse: {result['answer'][:220]!r}")
    finally:
        await client.close()


if __name__ == "__main__":
    asyncio.run(main())
