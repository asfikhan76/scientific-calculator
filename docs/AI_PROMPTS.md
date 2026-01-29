# AI Prompt Templates

Use these templates when calling the AI to get step-by-step explanations. Always ask the model to return JSON when possible for easier parsing.

## Example (JSON output expected)
{
  "prompt": "Explain step-by-step how to compute: {expression}. Return JSON with fields: steps (array of {desc, value, latex}), summary, and difficulty.",
  "context_limit": 1500
}

## Gemini example
- Instruct Gemini to be concise and deterministic. Ask for short steps and JSON output.

## OpenAI example (chat)
User message:
"Explain step-by-step how to compute: {expression}. Return a JSON object with `steps`, `summary` and `latex` fields. Be concise and avoid hallucinations."

## Fallback (local)
If no network or AI key is available, generate a deterministic local explanation for basic arithmetic by splitting steps into operator precedence and numeric evaluation.

Security: sanitize the expression before sending; do not include device identifiers in requests. Always inform users when their expression is sent to a third-party service (privacy policy).