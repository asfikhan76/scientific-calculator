# AI Prompt Templates

This file contains example prompts and expected JSON schema for the AI explanation endpoint.

Example request prompt (send as user content):

```
Explain step-by-step how to compute the expression: {expression}
Return JSON with fields: {
  "steps": [ { "desc": "", "value": "", "latex": "" }, ... ],
  "summary": "short summary",
  "latex": "full expression in LaTeX",
  "difficulty": "Easy|Medium|Hard"
}
Only return valid JSON in the response body with the above fields. Avoid additional commentary or API keys.
```

Fallback (local template):

For arithmetic operations, use simple local templates like:
- "Compute left-to-right following operator precedence: ..."
- Provide step list like: ["3 + 4 = 7", "7 * 2 = 14"]

Security notes:
- Sanitize expressions before sending (allow only digits, operators, parentheses, letters for functions, and x variable). Do not send arbitrary user-provided text or device identifiers.
