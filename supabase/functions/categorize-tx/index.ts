// Supabase Edge Function: categorize-tx
// Uses Groq model: openai/gpt-oss-20b
// Deploy: supabase functions deploy categorize-tx
// Secret: supabase secrets set GROQ_API_KEY=<your_groq_key>

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

const ALLOWED_EXPENSE_CATEGORIES = [
  "Foods",
  "Transport",
  "Household",
  "Subscriptions",
  "Health",
  "Fashion",
  "Travel",
  "Internet",
  "Installment",
  "Entertainment",
];

const ALLOWED_INCOME_CATEGORIES = [
  "Salary",
  "Freelance",
  "Dividend",
  "Bonus",
  "Reimbursement",
];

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
    const text = String(body.text ?? "").slice(0, 1000);
    const merchant = String(body.merchant ?? "").slice(0, 200);
    const txType = String(body.txType ?? "EXPENSE").toUpperCase();
    const customCategories: string[] = Array.isArray(body.categories)
      ? body.categories.map((c: unknown) => String(c))
      : (txType === "INCOME" ? ALLOWED_INCOME_CATEGORIES : ALLOWED_EXPENSE_CATEGORIES);

    const prompt = [
      "Klasifikasikan transaksi bank/e-wallet Indonesia ini ke tepat satu kategori dari daftar yang tersedia.",
      `Tipe transaksi: ${txType}`,
      `Merchant: ${merchant}`,
      `Teks notifikasi: ${text}`,
      `Kategori tersedia: ${customCategories.join(", ")}`,
      'Balas HANYA JSON valid: {"category":"...","confidence":0.0,"merchant_clean":"...","is_transfer":false}',
    ].join("\n");

    const groqResp = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${groqApiKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        model: "openai/gpt-oss-20b",
        temperature: 0.1,
        response_format: { type: "json_object" },
        messages: [
          {
            role: "system",
            content: "You are a strict financial transaction classifier. Output JSON only.",
          },
          { role: "user", content: prompt },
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

    const chosen = String(parsed.category ?? "");
    const safeCategory = customCategories.includes(chosen)
      ? chosen
      : customCategories[0] ?? "Foods";

    return new Response(
      JSON.stringify({
        category: safeCategory,
        confidence: Number(parsed.confidence ?? 0.7),
        merchant_clean: String(parsed.merchant_clean ?? merchant),
        is_transfer: Boolean(parsed.is_transfer ?? false),
        model: "openai/gpt-oss-20b",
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
