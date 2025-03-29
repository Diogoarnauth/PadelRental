insert into users(name, email, token) values
    ('Carolina', 'carolcoelho@gmail.com', '51454620-c5f7-4a03-9661-b8c3a3af5afc');
    ('Diogo', 'diogoleitao@gmail.com', '282b0bdb-7e1a-469e-a024-c8ef4cdc3a1f');
    ('Renata', 'renatacastanheira@gmail.com', '5e0f835d-da06-4440-91b9-04a9fd0b40fe');


insert into clubs (name, owner) values
    ('Macaquinhos', 1),
    ('ClubeDosBenfiquistas', 2),
    ('PADDEL_IS_THE_BEST', 3);

insert  into courts (name, club) values
    ('A24', 1),
    ('A90', 1),
    ('B02', 2);

insert into rentals (date, duration, club_id, user_id, court_id) values
  ('2025-03-29', 2, 1, 1, 1),
  ('2025-03-30', 1, 1, 2, 2),
  ('2025-04-01', 3, 2, 3, 3);








