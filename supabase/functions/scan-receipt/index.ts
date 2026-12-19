// Supabase Edge Function: scan-receipt
// Uses Groq multimodal model: qwen/qwen3.8-27b
// Deploy: supabase functions deploy scan-receipt
// Secret: supabase secrets set GROQ_API_KEY=<your_groq_key>

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const authHeader = req.headers.get("Authorization");
    if (!authHeader) {
      return new Response(JSON.stringify({ error: "Missing Authorization header" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
    const supabaseAnonKey = Deno.env.get("SUPABASE_ANON_KEY") ?? "";
    const groqApiKey = Deno.env.get("GROQ_API_KEY");

    if (!groqApiKey) {
      return new Response(JSON.stringify({ error: "GROQ_API_KEY not configured on backend" }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const supabase = createClient(supabaseUrl, supabaseAnonKey, {
      global: { headers: { Authorization: authHeader } },
    });
    const { data: userData, error: userErr } = await supabase.auth.getUser();
    if (userErr || !userData?.user) {
      return new Response(JSON.stringify({ error: "Unauthorized user" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const body = await req.json();
    const imageBase64 = String(body.imageBase64 ?? "");
    const mimeType = String(body.mimeType ?? "image/jpeg");
    if (!imageBase64 || imageBase64.length > 4_000_000) {
      return new Response(JSON.stringify({ error: "Resized receipt image is missing or too large" }), {
        status: 400,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const categories: string[] = Array.isArray(body.categories)
      ? body.categories.map((c: unknown) => String(c))
      : ["Foods", "Transport", "Household", "Health", "Fashion", "Entertainment", "Travel", "Internet", "Installment"];

    const promptText = [
      "Baca foto struk belanja/pembayaran ini dan kembalikan draft transaksi dalam JSON.",
      `Kategori tersedia: ${categories.join(", ")}`,
      "Aturan: total harus angka integer bulat dalam satuan mata uang utama (misal IDR 54000).",
      'Balas HANYA JSON: {"merchant":"...","total_amount":0,"currency":"IDR","category":"Foods","notes":"ringkasan item singkat","confidence":0.0}',
    ].join("\n");

    const groqResp = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${groqApiKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        model: "qwen/qwen3.8-27b",
        temperature: 0.1,
        response_format: { type: "json_object" },
        messages: [
          {
            role: "system",
            content: "You extract receipt fields into strict JSON draft data for user confirmation.",
          },
          {
            role: "user",
            content: [
              { type: "text", text: promptText },
              {
                type: "image_url",
                image_url: { url: `data:${mimeType};base64,${imageBase64}` },
              },
            ],
          },
        ],
      }),
    });

    if (!groqResp.ok) {
      const errText = await groqResp.text();
      return new Response(JSON.stringify({ error: `Groq upstream error: ${groqResp.status}`, detail: errText }), {
        status: 502,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const groqData = await groqResp.json();
    const rawContent = groqData?.choices?.[0]?.message?.content ?? "{}";
    let parsed: Record<string, unknown> = {};
    try {
      parsed = JSON.parse(rawContent);
    } catch {
      parsed = {};
    }

    const rawAmount = Number(parsed.total_amount ?? 0);
    const safeAmount = Number.isFinite(rawAmount) && rawAmount > 0 ? Math.round(rawAmount) : 0;
    const chosenCat = String(parsed.category ?? "");

    return new Response(
      JSON.stringify({
        merchant: String(parsed.merchant ?? ""),
        total_amount: safeAmount,
        currency: String(parsed.currency ?? "IDR"),
        category: categories.includes(chosenCat) ? chosenCat : (categories[0] ?? "Foods"),
        notes: String(parsed.notes ?? ""),
        confidence: Number(parsed.confidence ?? 0.7),
        is_draft: true,
        model: "qwen/qwen3.8-27b",
      }),
      { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } },
    );
  } catch (err) {
    return new Response(JSON.stringify({ error: String(err) }), {
      status: 500,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  }
});
