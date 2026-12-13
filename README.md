# SmartCart-AI
Cache-First Conversational E-Commerce Search &amp; Personalisation Service


Architecture & Flow

1. API Layer (Java 21 + Spring Boot + REST/gRPC):
   • Expose /api/v1/search (REST) and a SearchService (gRPC) that accepts a userId, sessionId, and a messy natural-language query (e.g., "cheap ingredients for butter chicken tonight, no dairy").
2. Cache-First & Semantic Caching Layer (Redis):
   • Exact/Normalized Cache: Check Redis first for normalized query + user-segment keys to return sub-10ms responses without hitting any LLM.
   • Session Memory: Store the user's last 5 search turns and dietary/brand preferences in Redis with a TTL.
3. LLM Query Understanding & Guardrails (Spring AI / LangChain4j + Gemini/OpenAI):
   • Prompt Engineering & Structured Output: Send the raw query + Redis session context to an LLM to output a strict JSON object containing: intent, rewrittenQuery, expandedSynonyms, excludedAttributes (e.g., "dairy"), and priceCeiling.
   • GDPR PII Scrubber: Add a pre-LLM filter/interceptor that strips emails, phone numbers, or addresses before sending prompts externally, plus a DELETE /api/v1/users/{id}/gdpr endpoint that purges user state across Redis and Kafka.
4. Real-Time Personalisation Pipeline (Kafka):
   • Publish search and click events (SearchPerformedEvent, ItemClickedEvent) to a Kafka topic.
   • A Spring Kafka consumer aggregates user affinity (e.g., preferred categories, budget tier) in real time and updates the user's profile store.
5. A/B Testing & Observability (OpenTelemetry + Docker Compose):
   • Add a simple feature flag / hash-based bucketing (Bucket A: Keyword Search vs. Bucket B: LLM-Expanded Search) logged in structured JSON.
   • Instrument with OpenTelemetry (exporting traces to Jaeger/Zipkin in Docker Compose) to measure LLM token usage, cache hit ratio, and p99 latency.