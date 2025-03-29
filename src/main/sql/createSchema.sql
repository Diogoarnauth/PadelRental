drop table if exists rentals;
drop table if exists courts;
drop table if exists clubs;
drop table if exists users;

create table users (
  uid serial primary key,
  name varchar(80),
  email varchar(100) unique
  token varchar(100) unique
);

create table clubs (
  cid serial primary key,
  name varchar(80) unique,
  owner int references users(uid)
);

create table courts (
  crid serial primary key,
  name varchar(80),
  club int references clubs(cid)
);

CREATE TABLE rentals (
  rid serial PRIMARY KEY,
  date date,
  duration int, -- in hours
  club_id int REFERENCES clubs(cid),
  user_id int REFERENCES users(uid),
  court_id int REFERENCES courts(crid)
);


