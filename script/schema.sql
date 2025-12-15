create type continent_name as enum ('AFRICA', 'EUROPA', 'ASIA', 'AMERICA');

CREATE TABLE Team(                                           id serial primary key,
                                                             name varchar(255) not null,
                                                             continent continent_name not null
);

create type position_player as enum ('GK', 'DEF', 'MIDF', 'STR');

create table Player(                                         id serial primary key,
                                                             name varchar(255) not null,
                                                             age int,
                                                             position position_player not null,
                                                             team_id int not null,
                                                             constraint fk_team foreign key (team_id) references team (id)
);
