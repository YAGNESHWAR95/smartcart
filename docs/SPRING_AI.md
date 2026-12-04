# Spring AI Integration with MongoDB

## 1. Architecture

SmartCart implements an AI-powered shopping assistant using **Spring AI** (`ChatClient` and `PromptTemplate`) grounded in live **MongoDB** product data and approved store policy documents:

1. Customer sends a question from the React `AIChatWidget` to `POST /api/ai/assistant`.
2. `AiRateLimiter` enforces a per-client sliding-window limit (default: 20 requests/minute) and request length is validated (`<= 500` characters).
3. `ProductRetrievalService` parses budget expressions (e.g., `under 2000`, `below 1500`, `above 5000`) and product keywords, then queries active products from MongoDB via `ProductRepository` and `CategoryService`.
4. `StorePolicyService` retrieves approved shipping, return/refund, warranty, payment, and cancellation policy text.
5. `AiAssistantService` sanitizes catalog fields to mitigate prompt injection, formats a `PromptTemplate`, and calls Spring AI `ChatClient` with a strict system prompt prohibiting invented prices, discounts, stock counts, specifications, or order modifications.
6. If an external LLM API key is not configured (`SPRING_AI_OPENAI_API_KEY`) or the LLM provider is unreachable, `AiAssistantService` gracefully falls back to a deterministic MongoDB-grounded catalog/policy summary so the feature always stays functional and factual.

## 2. Supported Capabilities

- **Natural-language product search:** `"Show me wireless headphones"`
- **Budget-constrained recommendations:** `"Suggest a laptop bag under 2000 rupees"`
- **Product comparisons:** `"Compare smartphones"`
- **Specification Q&A:** `"Which products are suitable for office use?"`
- **Store policy Q&A:** `"What is the return policy?"`

## 3. Configuring Live LLM Providers

SmartCart uses Spring AI (`spring-ai-starter-model-openai`), preconfigured for **Google Gemini** via Google's OpenAI-compatible endpoint (and also compatible with OpenAI, Groq, or local Ollama).

### Option A: Google Gemini API Key (Default)
```env
GEMINI_API_KEY=your-google-gemini-api-key
SPRING_AI_OPENAI_BASE_URL=https://generativelanguage.googleapis.com/v1beta/openai
SPRING_AI_OPENAI_COMPLETIONS_PATH=/chat/completions
SPRING_AI_OPENAI_CHAT_MODEL=gemini-2.5-flash
```
(`GOOGLE_API_KEY` is also accepted automatically.)

### Option B: OpenAI
```env
SPRING_AI_OPENAI_API_KEY=your-openai-api-key
SPRING_AI_OPENAI_BASE_URL=https://api.openai.com
SPRING_AI_OPENAI_COMPLETIONS_PATH=/v1/chat/completions
SPRING_AI_OPENAI_CHAT_MODEL=gpt-4o-mini
```

### Option C: Local Ollama (OpenAI-compatible mode)
```env
SPRING_AI_OPENAI_API_KEY=ollama
SPRING_AI_OPENAI_BASE_URL=http://localhost:11434
SPRING_AI_OPENAI_COMPLETIONS_PATH=/v1/chat/completions
SPRING_AI_OPENAI_CHAT_MODEL=llama3.2
```

## 4. Optional Enhancement: MongoDB Atlas Vector Search (RAG)

For semantic vector retrieval on large catalogs, you can add `spring-ai-starter-vector-store-mongodb-atlas` and index product descriptions + policy documents as embeddings while still fetching authoritative `price` and `stockQuantity` live from MongoDB `products` before answering.
