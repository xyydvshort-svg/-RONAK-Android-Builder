-- RONAK Android Builder: Supabase starter schema
-- Run this in Supabase Dashboard > SQL Editor.
-- Row Level Security ensures each signed-in user can access only their own rows.

create table if not exists public.user_profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text,
  created_at timestamptz not null default now()
);

create table if not exists public.projects (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  name text not null,
  package_name text not null,
  template text not null default 'Basic Compose App',
  project_data jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

alter table public.user_profiles enable row level security;
alter table public.projects enable row level security;

create policy "Users read own profile" on public.user_profiles
for select to authenticated using (auth.uid() = id);
create policy "Users insert own profile" on public.user_profiles
for insert to authenticated with check (auth.uid() = id);
create policy "Users update own profile" on public.user_profiles
for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);

create policy "Users read own projects" on public.projects
for select to authenticated using (auth.uid() = owner_id);
create policy "Users create own projects" on public.projects
for insert to authenticated with check (auth.uid() = owner_id);
create policy "Users update own projects" on public.projects
for update to authenticated using (auth.uid() = owner_id) with check (auth.uid() = owner_id);
create policy "Users delete own projects" on public.projects
for delete to authenticated using (auth.uid() = owner_id);

create index if not exists projects_owner_id_idx on public.projects(owner_id);
