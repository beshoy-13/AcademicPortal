/*==============================================================*/
/* DBMS name:      Microsoft SQL Server 2017                    */
/* Created on:     5/4/2026 4:52:16 PM                          */
/*==============================================================*/


if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('CREDENTIAL') and o.name = 'FK_CREDENTI_EARNS_STUDENT')
alter table CREDENTIAL
   drop constraint FK_CREDENTI_EARNS_STUDENT
go

if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('CREDENTIAL') and o.name = 'FK_CREDENTI_GRANTS_PROGRAM')
alter table CREDENTIAL
   drop constraint FK_CREDENTI_GRANTS_PROGRAM
go

if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('ENROLLMENT') and o.name = 'FK_ENROLLME_RECEIVES_PROGRAM')
alter table ENROLLMENT
   drop constraint FK_ENROLLME_RECEIVES_PROGRAM
go

if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('ENROLLMENT') and o.name = 'FK_ENROLLME_REGISTERS_STUDENT')
alter table ENROLLMENT
   drop constraint FK_ENROLLME_REGISTERS_STUDENT
go

if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('LEARNING_UNIT') and o.name = 'FK_LEARNING_CONTAINS_PROGRAM')
alter table LEARNING_UNIT
   drop constraint FK_LEARNING_CONTAINS_PROGRAM
go

if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('PROGRAM') and o.name = 'FK_PROGRAM_CLASSIFIE_CATEGORY')
alter table PROGRAM
   drop constraint FK_PROGRAM_CLASSIFIE_CATEGORY
go

if exists (select 1
   from sys.sysreferences r join sys.sysobjects o on (o.id = r.constid and o.type = 'F')
   where r.fkeyid = object_id('PROGRAM') and o.name = 'FK_PROGRAM_HOSTS_INSTRUCT')
alter table PROGRAM
   drop constraint FK_PROGRAM_HOSTS_INSTRUCT
go

if exists (select 1
            from  sysobjects
           where  id = object_id('CATEGORY')
            and   type = 'U')
   drop table CATEGORY
go

if exists (select 1
            from  sysindexes
           where  id    = object_id('CREDENTIAL')
            and   name  = 'EARNS_FK'
            and   indid > 0
            and   indid < 255)
   drop index CREDENTIAL.EARNS_FK
go

if exists (select 1
            from  sysobjects
           where  id = object_id('CREDENTIAL')
            and   type = 'U')
   drop table CREDENTIAL
go

if exists (select 1
            from  sysindexes
           where  id    = object_id('ENROLLMENT')
            and   name  = 'REGISTERS_FK'
            and   indid > 0
            and   indid < 255)
   drop index ENROLLMENT.REGISTERS_FK
go

if exists (select 1
            from  sysobjects
           where  id = object_id('ENROLLMENT')
            and   type = 'U')
   drop table ENROLLMENT
go

if exists (select 1
            from  sysobjects
           where  id = object_id('INSTRUCTOR')
            and   type = 'U')
   drop table INSTRUCTOR
go

if exists (select 1
            from  sysindexes
           where  id    = object_id('LEARNING_UNIT')
            and   name  = 'CONTAINS_FK'
            and   indid > 0
            and   indid < 255)
   drop index LEARNING_UNIT.CONTAINS_FK
go

if exists (select 1
            from  sysobjects
           where  id = object_id('LEARNING_UNIT')
            and   type = 'U')
   drop table LEARNING_UNIT
go

if exists (select 1
            from  sysindexes
           where  id    = object_id('PROGRAM')
            and   name  = 'HOSTS_FK'
            and   indid > 0
            and   indid < 255)
   drop index PROGRAM.HOSTS_FK
go

if exists (select 1
            from  sysobjects
           where  id = object_id('PROGRAM')
            and   type = 'U')
   drop table PROGRAM
go

if exists (select 1
            from  sysobjects
           where  id = object_id('STUDENT')
            and   type = 'U')
   drop table STUDENT
go

/*==============================================================*/
/* Table: CATEGORY                                              */
/*==============================================================*/
create table CATEGORY (
   CATEGORY_ID          int                  not null,
   CATEGORY_NAME        varchar(20)          null,
   constraint PK_CATEGORY primary key (CATEGORY_ID)
)
go

/*==============================================================*/
/* Table: CREDENTIAL                                            */
/*==============================================================*/
create table CREDENTIAL (
   CREDENTIAL_ID        int                  not null,
   STUDENT_ID           int                  not null,
   PROGRAM_ID           int                  not null,
   VERIFICATION_CODE    varchar(20)          null,
   ISSUED_DATE          datetime             null,
   constraint PK_CREDENTIAL primary key (CREDENTIAL_ID)
)
go

/*==============================================================*/
/* Index: EARNS_FK                                              */
/*==============================================================*/




create nonclustered index EARNS_FK on CREDENTIAL (STUDENT_ID ASC)
go

/*==============================================================*/
/* Table: ENROLLMENT                                            */
/*==============================================================*/
create table ENROLLMENT (
   ENROLLMENT_ID        int                  not null,
   STUDENT_ID           int                  not null,
   PROGRAM_ID           int                  not null,
   SIGNUP_DATE          datetime             null,
   UNITS_COMPLETED      int                  null,
   PROGRESS_PCT         int                  null,
   constraint PK_ENROLLMENT primary key (ENROLLMENT_ID)
)
go

/*==============================================================*/
/* Index: REGISTERS_FK                                          */
/*==============================================================*/




create nonclustered index REGISTERS_FK on ENROLLMENT (STUDENT_ID ASC)
go

/*==============================================================*/
/* Table: INSTRUCTOR                                            */
/*==============================================================*/
create table INSTRUCTOR (
   INSTRUCTOR_ID        int                  not null,
   FULL_NAME            varchar(20)          null,
   EMAIL                varchar(20)          null,
   constraint PK_INSTRUCTOR primary key (INSTRUCTOR_ID)
)
go

/*==============================================================*/
/* Table: LEARNING_UNIT                                         */
/*==============================================================*/
create table LEARNING_UNIT (
   UNIT_ID              int                  not null,
   PROGRAM_ID           int                  null,
   SEQUENCE_ORDER       int                  null,
   UNIT_TITLE           varchar(20)          null,
   ESTIMATED_TIME       int                  null,
   constraint PK_LEARNING_UNIT primary key (UNIT_ID)
)
go

/*==============================================================*/
/* Index: CONTAINS_FK                                           */
/*==============================================================*/




create nonclustered index CONTAINS_FK on LEARNING_UNIT (PROGRAM_ID ASC)
go

/*==============================================================*/
/* Table: PROGRAM                                               */
/*==============================================================*/
create table PROGRAM (
   PROGRAM_ID           int                  not null,
   TITLE                varchar(20)          null,
   DIFFICYLTY_LEVEL     varchar(20)          null,
   REGISTRATION_FEE     decimal              null,
   STATUS               varchar(15)          null,
   CATEGORY_ID          int                  not null,
   INSTRUCTOR_ID        int                  not null,
   constraint PK_PROGRAM primary key (PROGRAM_ID)
)
go

/*==============================================================*/
/* Index: HOSTS_FK                                              */
/*==============================================================*/




create nonclustered index HOSTS_FK on PROGRAM (INSTRUCTOR_ID ASC)
go

/*==============================================================*/
/* Table: STUDENT                                               */
/*==============================================================*/
create table STUDENT (
   STUDENT_ID           int                  not null,
   FULL_NAME            varchar(20)          null,
   EMAIL                varchar(20)          null,
   ACCOUNT_CREATED      datetime             null,
   constraint PK_STUDENT primary key (STUDENT_ID)
)
go

alter table CREDENTIAL
   add constraint FK_CREDENTI_EARNS_STUDENT foreign key (STUDENT_ID)
      references STUDENT (STUDENT_ID)
go

alter table CREDENTIAL
   add constraint FK_CREDENTI_GRANTS_PROGRAM foreign key (PROGRAM_ID)
      references PROGRAM (PROGRAM_ID)
go

alter table ENROLLMENT
   add constraint FK_ENROLLME_RECEIVES_PROGRAM foreign key (PROGRAM_ID)
      references PROGRAM (PROGRAM_ID)
go

alter table ENROLLMENT
   add constraint FK_ENROLLME_REGISTERS_STUDENT foreign key (STUDENT_ID)
      references STUDENT (STUDENT_ID)
go

alter table LEARNING_UNIT
   add constraint FK_LEARNING_CONTAINS_PROGRAM foreign key (PROGRAM_ID)
      references PROGRAM (PROGRAM_ID)
go

alter table PROGRAM
   add constraint FK_PROGRAM_CLASSIFIE_CATEGORY foreign key (CATEGORY_ID)
      references CATEGORY (CATEGORY_ID)
go

alter table PROGRAM
   add constraint FK_PROGRAM_HOSTS_INSTRUCT foreign key (INSTRUCTOR_ID)
      references INSTRUCTOR (INSTRUCTOR_ID)
go



-- ============================================================
-- 1. CATEGORY
-- ============================================================
INSERT INTO CATEGORY (CATEGORY_ID, CATEGORY_NAME) VALUES
(1, 'Data Science'),
(2, 'Web Development'),
(3, 'Cybersecurity'),
(4, 'Business'),
(5, 'Design');

-- ============================================================
-- 2. INSTRUCTOR
-- ============================================================
INSERT INTO INSTRUCTOR (INSTRUCTOR_ID, FULL_NAME, EMAIL) VALUES
(1, 'Dr. Ahmed Khalil',   'ahmed.khalil@edu.com'),
(2, 'Sarah Mitchell',     'sarah.m@edu.com'),
(3, 'James Carter',       'j.carter@edu.com'),
(4, 'Nora Hassan',        'nora.h@edu.com'),
(5, 'Mark Williams',      'mark.w@edu.com');

-- ============================================================
-- 3. PROGRAM
-- ============================================================
INSERT INTO PROGRAM (PROGRAM_ID, TITLE, DIFFICYLTY_LEVEL, REGISTRATION_FEE, STATUS, CATEGORY_ID, INSTRUCTOR_ID) VALUES
(1, 'ML Fundamentals',    'Beginner',     199.99, 'Active',   1, 1),
(2, 'Python for Data',    'Intermediate', 149.99, 'Active',   1, 1),
(3, 'React Bootcamp',     'Intermediate', 179.99, 'Active',   2, 2),
(4, 'Full Stack Dev',     'Advanced',     299.99, 'Active',   2, 2),
(5, 'Ethical Hacking',    'Advanced',     249.99, 'Active',   3, 3),
(6, 'Network Security',   'Beginner',     129.99, 'Active',   3, 3),
(7, 'MBA Essentials',     'Intermediate', 399.99, 'Active',   4, 4),
(8, 'UI/UX Design',       'Beginner',     159.99, 'Active',   5, 5),
(9, 'Advanced SQL',       'Advanced',     189.99, 'Inactive', 1, 1),
(10,'Figma Masterclass',  'Intermediate', 119.99, 'Active',   5, 5);

-- ============================================================
-- 4. LEARNING_UNIT
-- ============================================================
INSERT INTO LEARNING_UNIT (UNIT_ID, PROGRAM_ID, SEQUENCE_ORDER, UNIT_TITLE, ESTIMATED_TIME) VALUES
-- ML Fundamentals (Program 1)
(1,  1, 1, 'Intro to ML',         60),
(2,  1, 2, 'Supervised Learning', 90),
(3,  1, 3, 'Model Evaluation',    75),
-- Python for Data (Program 2)
(4,  2, 1, 'Python Basics',       60),
(5,  2, 2, 'Pandas & NumPy',      90),
(6,  2, 3, 'Data Visualization',  80),
-- React Bootcamp (Program 3)
(7,  3, 1, 'JSX & Components',    70),
(8,  3, 2, 'State & Props',       85),
(9,  3, 3, 'React Hooks',         90),
-- Full Stack Dev (Program 4)
(10, 4, 1, 'HTML & CSS Review',   60),
(11, 4, 2, 'Node.js Basics',      90),
(12, 4, 3, 'REST APIs',           100),
-- Ethical Hacking (Program 5)
(13, 5, 1, 'Recon Techniques',    75),
(14, 5, 2, 'Exploitation Basics', 90),
-- Network Security (Program 6)
(15, 6, 1, 'OSI Model Review',    60),
(16, 6, 2, 'Firewalls & VPNs',    70),
-- MBA Essentials (Program 7)
(17, 7, 1, 'Business Strategy',   80),
(18, 7, 2, 'Financial Analysis',  90),
-- UI/UX Design (Program 8)
(19, 8, 1, 'Design Principles',   60),
(20, 8, 2, 'Wireframing',         75),
-- Advanced SQL (Program 9)
(21, 9, 1, 'Joins & Subqueries',  80),
(22, 9, 2, 'Stored Procedures',   90),
-- Figma Masterclass (Program 10)
(23, 10, 1, 'Figma Interface',    50),
(24, 10, 2, 'Prototyping',        70);

-- ============================================================
-- 5. STUDENT
-- ============================================================
INSERT INTO STUDENT (STUDENT_ID, FULL_NAME, EMAIL, ACCOUNT_CREATED) VALUES
(1, 'Ali Hassan',      'ali.h@mail.com',     '2024-01-10'),
(2, 'Mona Samir',      'mona.s@mail.com',    '2024-02-15'),
(3, 'Omar Fathy',      'omar.f@mail.com',    '2024-03-20'),
(4, 'Layla Nasser',    'layla.n@mail.com',   '2024-04-05'),
(5, 'Youssef Adel',    'youssef.a@mail.com', '2024-05-18'),
(6, 'Hana Mostafa',    'hana.m@mail.com',    '2024-06-22'),
(7, 'Karim Tarek',     'karim.t@mail.com',   '2024-07-30'),
(8, 'Dina Walid',      'dina.w@mail.com',    '2024-08-14'),
(9, 'Sami Ibrahim',    'sami.i@mail.com',    '2024-09-01'),
(10,'Rania Khaled',    'rania.k@mail.com',   '2024-10-10');

-- ============================================================
-- 6. ENROLLMENT
-- (signup_date mix: some last month April 2026, some older)
-- ============================================================
INSERT INTO ENROLLMENT (ENROLLMENT_ID, STUDENT_ID, PROGRAM_ID, SIGNUP_DATE, UNITS_COMPLETED, PROGRESS_PCT) VALUES
(1,  1, 1,  '2026-04-02', 3, 100),  -- Ali      -> ML Fundamentals     (completed)
(2,  1, 3,  '2026-04-05', 1, 33),   -- Ali      -> React Bootcamp
(3,  2, 1,  '2026-04-08', 2, 66),   -- Mona     -> ML Fundamentals
(4,  2, 7,  '2026-04-10', 0, 0),    -- Mona     -> MBA Essentials       (no progress)
(5,  3, 2,  '2026-04-12', 3, 100),  -- Omar     -> Python for Data      (completed)
(6,  3, 5,  '2026-04-15', 1, 50),   -- Omar     -> Ethical Hacking
(7,  4, 3,  '2026-04-18', 0, 0),    -- Layla    -> React Bootcamp       (no progress)
(8,  4, 8,  '2026-04-20', 2, 100),  -- Layla    -> UI/UX Design         (completed)
(9,  5, 4,  '2026-04-22', 1, 33),   -- Youssef  -> Full Stack Dev
(10, 5, 1,  '2026-04-25', 3, 100),  -- Youssef  -> ML Fundamentals      (completed)
(11, 6, 6,  '2026-04-27', 0, 0),    -- Hana     -> Network Security     (no progress)
(12, 6, 10, '2026-04-28', 1, 50),   -- Hana     -> Figma Masterclass
(13, 7, 1,  '2026-04-01', 2, 66),   -- Karim    -> ML Fundamentals
(14, 7, 2,  '2026-04-03', 3, 100),  -- Karim    -> Python for Data      (completed)
(15, 8, 8,  '2025-11-10', 2, 100),  -- Dina     -> UI/UX Design         (older signup)
(16, 8, 9,  '2025-12-05', 1, 50),   -- Dina     -> Advanced SQL
(17, 9, 7,  '2026-03-15', 1, 50),   -- Sami     -> MBA Essentials
(18, 10,1,  '2026-02-20', 3, 100),  -- Rania    -> ML Fundamentals      (completed)
(19, 9, 1,  '2026-04-30', 0, 0),    -- Sami     -> ML Fundamentals      (no progress, last month)
(20, 10,3,  '2026-04-29', 0, 0);    -- Rania    -> React Bootcamp       (no progress, last month)

-- ============================================================
-- 7. CREDENTIAL
-- (issued for enrollments where PROGRESS_PCT = 100)
-- ============================================================
INSERT INTO CREDENTIAL (CREDENTIAL_ID, STUDENT_ID, PROGRAM_ID, VERIFICATION_CODE, ISSUED_DATE) VALUES
(1, 1,  1,  'CRED-ML-2026-001',  '2026-04-10'),  -- Ali      -> ML Fundamentals
(2, 3,  2,  'CRED-PY-2026-002',  '2026-04-20'),  -- Omar     -> Python for Data
(3, 4,  8,  'CRED-UX-2026-003',  '2026-04-25'),  -- Layla    -> UI/UX Design
(4, 5,  1,  'CRED-ML-2026-004',  '2026-04-28'),  -- Youssef  -> ML Fundamentals
(5, 7,  2,  'CRED-PY-2026-005',  '2026-04-15'),  -- Karim    -> Python for Data
(6, 8,  8,  'CRED-UX-2025-006',  '2025-11-20'),  -- Dina     -> UI/UX Design
(7, 10, 1,  'CRED-ML-2026-007',  '2026-03-01');  -- Rania    -> ML Fundamentals