-- DormMing tables. Each row keeps its searchable columns and one JSON document with the rest.
create table if not exists users (
    id            text primary key,
    email         text not null unique,
    password_hash text,
    data          jsonb not null
);

create table if not exists dorms (
    id          text primary key,
    invite_code text not null unique,
    data        jsonb not null
);

create table if not exists transactions (
    id      text primary key,
    dorm_id text not null,
    kind    text not null,
    data    jsonb not null
);
create index if not exists transactions_dorm on transactions (dorm_id);

create table if not exists bills (
    id       text primary key,
    owner_id text not null,
    data     jsonb not null
);
create index if not exists bills_owner on bills (owner_id);
