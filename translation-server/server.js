const express = require('express');
const helmet = require('helmet');
const rateLimit = require('express-rate-limit');
require('dotenv').config();

const app = express();
app.use(helmet());
app.use(express.json({ limit: '32kb' }));
app.use(rateLimit({ windowMs: 60 * 60 * 1000, limit: 30, standardHeaders: 'draft-7', legacyHeaders: false }));

const API_KEY = process.env.SARVAM_API_KEY;
const PORT = Number(process.env.PORT || 8080);

const supported = new Set([
  'as-IN', 'bn-IN', 'brx-IN', 'doi-IN', 'gu-IN', 'hi-IN', 'kn-IN', 'ks-IN',
  'kok-IN', 'mai-IN', 'ml-IN', 'mni-IN', 'mr-IN', 'ne-IN', 'od-IN', 'pa-IN',
  'sa-IN', 'sat-IN', 'sd-IN', 'ta-IN', 'te-IN', 'ur-IN'
]);

async function translateOne(text, targetLanguageCode) {
  const response = await fetch('https://api.sarvam.ai/translate', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'api-subscription-key': API_KEY
    },
    body: JSON.stringify({
      input: text,
      source_language_code: 'en-IN',
      target_language_code: targetLanguageCode,
      model: 'sarvam-translate:v1',
      numerals_format: 'international'
    })
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(body.message || `Sarvam returned HTTP ${response.status}`);
  return body.translated_text;
}

app.get('/health', (_req, res) => res.json({ ok: true, service: 'KrishiBondhu UI translation proxy' }));

app.post('/api/translate/ui', async (req, res) => {
  try {
    if (!API_KEY) return res.status(503).json({ error: 'SARVAM_API_KEY is not configured on the server.' });
    const target = String(req.body?.target_language_code || '');
    const items = req.body?.items;
    if (!supported.has(target)) return res.status(400).json({ error: 'Unsupported Indian language code.' });
    if (!items || typeof items !== 'object' || Array.isArray(items)) return res.status(400).json({ error: 'items must be a key/text object.' });
    const entries = Object.entries(items);
    if (entries.length < 1 || entries.length > 150) return res.status(400).json({ error: 'Send between 1 and 150 UI strings.' });
    if (entries.some(([, text]) => typeof text !== 'string' || text.length > 400)) return res.status(400).json({ error: 'Each UI string must be plain text up to 400 characters.' });

    const translated = {};
    let cursor = 0;
    const worker = async () => {
      while (cursor < entries.length) {
        const index = cursor++;
        const [key, text] = entries[index];
        translated[key] = await translateOne(text, target);
      }
    };
    await Promise.all(Array.from({ length: Math.min(3, entries.length) }, worker));
    res.json({ target_language_code: target, translations: translated });
  } catch (error) {
    console.error('UI translation failed:', error.message);
    res.status(502).json({ error: 'Translation provider failed. Try again later.' });
  }
});

app.listen(PORT, () => console.log(`KrishiBondhu translation proxy listening on ${PORT}`));
