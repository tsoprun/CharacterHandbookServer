create table Account (
                         IDAccount int primary key identity,
                         Email nvarchar(100) not null unique,
                         PasswordHash nvarchar(200) not null,
                         Username nvarchar(50) not null,
                         Role nvarchar(20) not null default 'USER',
                         CreatedAt datetime2 not null default sysutcdatetime()
);

create table RefreshToken (
                              IDRefreshToken int primary key identity,
                              AccountID int not null foreign key references Account(IDAccount) on delete cascade,
                              TokenHash nvarchar(64) not null unique,
                              ExpiresAt datetime2 not null,
                              CreatedAt datetime2 not null default sysutcdatetime()
);

create table ContentType (
                             IDContentType int primary key identity,
                             Name nvarchar(50) not null
);

create table Content (
                         IDContent int primary key identity,
                         ContentKey nvarchar(100) not null,
                         SourceKey nvarchar(100) not null,
                         ContentTypeID int not null foreign key references ContentType(IDContentType),
                         AccountID int null foreign key references Account(IDAccount),
                         Name nvarchar(100) not null,
                         Data nvarchar(max) not null,
                         ImageName nvarchar(100) null,
                         UpdatedAt datetime2 not null default sysutcdatetime(),
                         unique (AccountID, SourceKey, ContentKey)
);

create table Character (
                           IDCharacter int primary key identity,
                           CharacterKey nvarchar(100) not null unique,
                           AccountID int not null foreign key references Account(IDAccount),
                           Name nvarchar(100) not null,
                           Race nvarchar(100) not null,
                           Class nvarchar(100) not null,
                           Level int not null,
                           Data nvarchar(max) not null,
                           ImageName nvarchar(100) null,
                           ActiveDevice nvarchar(100) not null,
                           UpdatedAt datetime2 not null default sysutcdatetime()
);

create table CharacterHidden (
                                 IDCharacterHidden int primary key identity,
                                 CharacterID int not null foreign key references Character(IDCharacter) on delete cascade,
                                 FieldName nvarchar(50) not null
);

create table Campaign (
                          IDCampaign int primary key identity,
                          Name nvarchar(100) not null,
                          JoinCode nvarchar(10) not null unique,
                          AccountID int not null foreign key references Account(IDAccount),
                          CreatedAt datetime2 not null default sysutcdatetime()
);

create table CampaignMember (
                                IDCampaignMember int primary key identity,
                                CampaignID int not null foreign key references Campaign(IDCampaign) on delete cascade,
                                AccountID int not null foreign key references Account(IDAccount),
                                CharacterID int null foreign key references Character(IDCharacter),
                                JoinedAt datetime2 not null default sysutcdatetime(),
                                unique (CampaignID, AccountID)
);

create table CampaignContent (
                                 IDCampaignContent int primary key identity,
                                 CampaignID int not null foreign key references Campaign(IDCampaign) on delete cascade,
                                 ContentID int not null foreign key references Content(IDContent),
                                 AccountID int not null foreign key references Account(IDAccount),
                                 SharedAt datetime2 not null default sysutcdatetime()
);

create table CampaignContentMember (
                                       IDCampaignContentMember int primary key identity,
                                       CampaignContentID int not null foreign key references CampaignContent(IDCampaignContent) on delete cascade,
                                       AccountID int not null foreign key references Account(IDAccount)
);

insert into ContentType (Name) values ('Spell'), ('Item'), ('Feat'), ('Race'), ('Class'), ('Subclass');