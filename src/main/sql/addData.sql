-- Inserir dados novamente, agora com a coluna password
insert into users(name, email, password, token) values
                                                    ('Carolina', 'carolcoelho@gmail.com', 'password123', '51454620-c5f7-4a03-9661-b8c3a3af5afc'),
                                                    ('Renata', 'renatacastanheira@gmail.com', 'password456', '282b0bdb-7e1a-469e-a024-c8ef4cdc3a1f'),
                                                    ('Diogo', 'diogoleitao@gmail.com', 'password789', '5e0f835d-da06-4440-91b9-04a9fd0b40fe');

insert into clubs(name, owner) values
                                   ('Macaquinhos', 1),
                                   ('ClubeDosBenfiquistas', 2),
                                   ('PADDEL_IS_THE_BEST', 3);

insert into courts(name, cid) values
                                  ('A24', 1),
                                  ('A90', 1),
                                  ('ahhh', 2),
                                  ('bhhhh',1),
                                  ('A24ahah',1),
                                  ('A9hahaha0',1);

insert into rentals(date, duration, cid, uid, crid) values
                                                        ('2025-04-12 14:00:00', 2, 1, 1, 1),
                                                        ('2026-03-12 14:00:00', 2, 1, 2, 1),
                                                        ('2026-03-12 17:00:00', 2, 1, 1, 1);