insert into users(token, name, email) values
    ('AB','Carolina', 'carolcoelho@gmail.com');
    ('ABC','Renata', 'renatacastanheira@gmail.com');
    ('ABCD','Diogo', 'diogoleitao@gmail.com');

insert into clubs (name, owner) values
    ('Macaquinhos', 1),
    ('ClubeDosBenfiquistas', 2),
    ('PADDEL_IS_THE_BEST', 3);

insert  into courts (name, club) values
    ('A24', 1),
    ('A90', 1),
    ('B02', 2);

insert into rentals (duration, user_id, court_id) values
    (2, 1, 1),
    (2, 2, 1),
    (10, 1, 2);

    --comit








