-- Wolfy Cloud Schema & Row-Level Security (RLS)
-- Strictly isolates all user financial records per auth.uid().
-- PIN hashes & salts are NEVER stored or synced to Supabase.

create extension if not exists pgcrypto;

-- 1. Cards / Wallets
create table if not exists public.cards (
    sync_uuid uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    local_id bigint,
    bank_name text not null,
    product_name text not null default '',
    card_type text not null,
    currency text not null default 'IDR',
    balance_or_limit bigint not null default 0,
    used_amount bigint not null default 0,
    installments_amount bigint not null default 0,
    design_preset text not null default 'MIDNIGHT',
    accent_hex bigint not null default 4280232510,
    due_day integer not null default 20,
    is_paid_this_month boolean not null default false,
    sort_order integer not null default 0,
    usage_count integer not null default 0,
    notes text not null default '',
    updated_at_millis bigint not null,
    is_deleted boolean not null default false
);

-- 2. Transactions (supports expenses, income, transfers, pending, admin fees, tombstones)
create table if not exists public.transactions (
    sync_uuid uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    local_id bigint,
    type text not null,
    amount bigint not null,
    admin_fee bigint not null default 0,
    currency text not null default 'IDR',
    description text not null,
    card_id bigint not null default 0,
    card_name text not null default '',
    destination_card_id bigint,
    destination_card_name text not null default '',
    is_transfer boolean not null default false,
    category text not null,
    timestamp_millis bigint not null,
    exclude_from_monthly_reports boolean not null default false,
    is_reimbursable boolean not null default false,
    is_reimbursed boolean not null default false,
    is_pending boolean not null default false,
    repeat_interval text not null default 'Never',
    notes text not null default '',
    receipt_remote_path text,
    source text not null default 'MANUAL',
    updated_at_millis bigint not null,
    is_deleted boolean not null default false
);

-- 3. Recurring Bills
create table if not exists public.bills (
    sync_uuid uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    local_id bigint,
    name text not null,
    amount bigint not null,
    currency text not null default 'IDR',
    frequency text not null default 'Monthly',
    due_day integer not null default 15,
    start_month_label text not null default '',
    category text not null default 'Household',
    card_name text not null default '',
    auto_debit boolean not null default false,
    is_paid_this_month boolean not null default false,
    last_paid_month_key text not null default '',
    is_overdue boolean not null default false,
    icon_key text not null default 'receipt',
    color_hex bigint not null default 4280232510,
    notes text not null default '',
    updated_at_millis bigint not null,
    is_deleted boolean not null default false
);

-- 4. Merchant Category Memory Rules
create table if not exists public.merchant_category_rules (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    merchant_key text not null,
    display_name text not null,
    category text not null,
    tx_type text not null default 'EXPENSE',
    updated_at_millis bigint not null,
    unique(user_id, merchant_key)
);

-- Indexes for sync queries
create index if not exists idx_cards_user_updated on public.cards (user_id, updated_at_millis);
create index if not exists idx_tx_user_updated on public.transactions (user_id, updated_at_millis);
create index if not exists idx_bills_user_updated on public.bills (user_id, updated_at_millis);
create index if not exists idx_rules_user_updated on public.merchant_category_rules (user_id, updated_at_millis);

-- Enable Row Level Security
alter table public.cards enable row level security;
alter table public.transactions enable row level security;
alter table public.bills enable row level security;
alter table public.merchant_category_rules enable row level security;

-- Strict auth.uid() policies
create policy "cards_owner_all" on public.cards
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "transactions_owner_all" on public.transactions
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "bills_owner_all" on public.bills
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "merchant_rules_owner_all" on public.merchant_category_rules
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- Private Storage bucket for resized receipt photos (path: receipts/<user_id>/<tx_uuid>.jpg)
insert into storage.buckets (id, name, public)
values ('receipts', 'receipts', false)
on conflict (id) do nothing;

create policy "receipts_owner_select" on storage.objects
    for select using (
        bucket_id = 'receipts'
        and auth.uid()::text = (storage.foldername(name))[1]
    );

create policy "receipts_owner_insert" on storage.objects
    for insert with check (
        bucket_id = 'receipts'
        and auth.uid()::text = (storage.foldername(name))[1]
    );

create policy "receipts_owner_delete" on storage.objects
    for delete using (
        bucket_id = 'receipts'
        and auth.uid()::text = (storage.foldername(name))[1]
    );
